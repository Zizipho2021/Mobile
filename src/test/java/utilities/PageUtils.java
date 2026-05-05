package utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

public class PageUtils {
    private final Properties config;
    private final WebDriverWait wait;
    private final AppiumDriver driver;
    private static final int TIMEOUT_SECONDS = 30;
    private final AtomicInteger actionCounter = new AtomicInteger(0);

    public PageUtils(AppiumDriver driver, Properties config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.driver = Objects.requireNonNull(driver, "driver must not be null");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));
    }

    /**
     * Returns a clickable element. If the element is not immediately clickable,
     * attempts to scroll to it (native Android only) then waits again.
     */
    public WebElement getElement(By nativeLocator, By webLocator) {
        String execType = config.getProperty("executionType");
        if (execType == null || execType.trim().isEmpty()) {
            throw new IllegalStateException("executionType is missing in config.properties");
        }


        if (execType.equalsIgnoreCase("nativeApp")) {
            return waitForClickable(nativeLocator, true);
        } else if (execType.equalsIgnoreCase("mobileWeb")) {
            return waitForClickable(webLocator, false);
        } else {
            throw new RuntimeException("Unsupported executionType: " + execType);
        }
    }

    /**
     * Returns a clickable element using a single locator.
     */
    public WebElement getElement(By locator) {
        if (locator == null) {
            throw new IllegalArgumentException("Locator must not be null");
        }

        return getElement(locator, locator);
    }

    /**
     * Returns an element only when it is both displayed (visible) and clickable.
     */
    public WebElement getEment(By nativeLocator, By webLocator) {
        String execType = config.getProperty("executionType");
        if (execType == null || execType.trim().isEmpty()) {
            throw new IllegalStateException("executionType is missing in config.properties");
        }

        if (execType.equalsIgnoreCase("nativeApp")) {
            return waitForVisibleAndClickable(nativeLocator, true);
        } else if (execType.equalsIgnoreCase("mobileWeb")) {
            return waitForVisibleAndClickable(webLocator, false);
        } else {
            throw new RuntimeException("Unsupported executionType: " + execType);
        }
    }

    /**
     * Single-locator overload for getEment.
     */
    public WebElement getEment(By locator) {
        if (locator == null) {
            throw new IllegalArgumentException("Locator must not be null");
        }
        return getEment(locator, locator);
    }

    /**
     * Click action with automatic screenshot capture.
     */
    public void click(By nativeLocator, By webLocator, String actionName) {
        WebElement element = getEment(nativeLocator, webLocator);
        element.click();
        captureActionScreenshot(actionName, "click");
    }

    /**
     * Type action with automatic screenshot capture.
     */
    public void type(By nativeLocator, By webLocator, String value, String actionName) {
        WebElement element = getEment(nativeLocator, webLocator);
        element.click();
        element.clear();
        element.sendKeys(value);
        captureActionScreenshot(actionName, "type");
    }

    /**
     * Click action for pre-fetched elements.
     */
    public void click(WebElement element, String actionName) {
        element.click();
        captureActionScreenshot(actionName, "click");
    }

    private void captureActionScreenshot(String actionName, String actionType) {
        String safeActionName = (actionName == null || actionName.trim().isEmpty())
                ? "action"
                : actionName.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        String fileName = String.format("%03d_%s_%s",
                actionCounter.incrementAndGet(), actionType, safeActionName);
        ScreenshotUtils.captureScreenshot(driver, fileName);
    }

    private boolean isAndroidNative() {
        String platform = config.getProperty("platformName", "");
        String executionType = config.getProperty("executionType", "");
        return platform.equalsIgnoreCase("Android") && executionType.equalsIgnoreCase("nativeApp");
    }

    public WebElement waitForClickable(By locator, boolean tryScroll) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            if (tryScroll && isAndroidNative()) {
                scrollToElement(locator);
            } else {
                scrollWebIntoView(locator);
            }
            // Try one more time after scrolling
            try {
                return new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS))
                        .until(ExpectedConditions.elementToBeClickable(locator));
            } catch (TimeoutException ex) {
                throw new TimeoutException(
                        "Element not clickable after scrolling. Locator: " + locator +
                        "\nOriginal cause: " + e.getMessage(), ex);
            }
        }
    }

    private WebElement waitForVisibleAndClickable(By locator, boolean tryScroll) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            if (tryScroll && isAndroidNative()) {
                scrollToElement(locator);
            } else {
                scrollWebIntoView(locator);
            }
            try {
                WebDriverWait retryWait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));
                retryWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                return retryWait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (TimeoutException ex) {
                throw new TimeoutException(
                        "Element is not visible and clickable after scrolling. Locator: " + locator +
                        "\nOriginal cause: " + e.getMessage(), ex);
            }
        }
    }

    private void scrollWebIntoView(By locator) {
        try {
            WebElement element = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
        } catch (Exception ignored) {
            // ignore and let final wait throw the actionable error
        }
    }

    /**
     * Scrolls to the element using UiScrollable (Android only).
     * Falls back to JS scrollIntoView for web context.
     */
    private void scrollToElement(By locator) {
        try {
            // Extract content-desc or text from the locator string for UiScrollable
            String locatorStr = locator.toString();
            String searchText = null;

            if (locatorStr.contains("content-desc=")) {
                searchText = locatorStr.replaceAll(".*content-desc='([^']+)'.*", "$1")
                                       .replaceAll(".*content-desc=\"([^\"]+)\".*", "$1");
            } else if (locatorStr.contains("text()=")) {
                searchText = locatorStr.replaceAll(".*text\\(\\)='([^']+)'.*", "$1")
                                       .replaceAll(".*text\\(\\)=\"([^\"]+)\".*", "$1");
            }

            if (searchText != null && !searchText.equals(locatorStr)) {
                By scrollLocator = By.xpath(
                    "//android.widget.ScrollView//*[@content-desc='" + searchText + "'] | " +
                    "//androidx.recyclerview.widget.RecyclerView//*[@content-desc='" + searchText + "']"
                );
                try {
                    // Use UiScrollable to scroll to content-desc
                    By uiScrollable = By.xpath(
                        "//*[@scrollable='true']//*[@content-desc='" + searchText + "']"
                    );
                    wait.until(ExpectedConditions.presenceOfElementLocated(uiScrollable));
                } catch (Exception ignored) {
                    // Scroll down manually via Appium scroll
                }
            }
            // Generic scroll: use AppiumDriver's mobile:scroll command
            ((AndroidDriver) driver).executeScript("mobile: scroll", java.util.Map.of(
                "strategy", "accessibility id",
                "selector", extractContentDesc(locator)
            ));
        } catch (Exception ignored) {
            // Swallow scroll errors — the wait retry will surface the real failure
        }
    }

    /**
     * Scrolls the screen up (towards the top) using Appium's mobile:scroll command.
     */
    public void scrollUp() {
        try {
            driver.executeScript("mobile: scroll", java.util.Map.of("direction", "up"));
        } catch (Exception ignored) {
            // Swallow scroll errors silently
        }
    }

    private String extractContentDesc(By locator) {
        String s = locator.toString();
        // Extract value from content-desc='...' or content-desc="..."
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("content-desc[=']\"?([^\"'\\]]+)\"?")
                .matcher(s);
        if (m.find()) return m.group(1);
        return s;
    }

    /**
     * Deterministic Android-native scroll to an element by visible text/description.
     */
    public void scrollIntoViewByText(String text) {
        if (!isAndroidNative()) return;
        String safeText = text.replace("\"", "\\\"");
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).setAsVerticalList()"
                            + ".scrollIntoView(new UiSelector().textContains(\"" + safeText + "\"))"
            ));
            return;
        } catch (Exception ignored) {
            // fallback below
        }

        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).setAsVerticalList()"
                            + ".scrollIntoView(new UiSelector().descriptionContains(\"" + safeText + "\"))"
            ));
        } catch (Exception ignored) {
            // keep original click/wait error as the final failure source
        }
    }
}
