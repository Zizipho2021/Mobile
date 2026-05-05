package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.PageUtils;

import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

public class AdminPage {

    AppiumDriver driver;
    Properties config;
    WebDriverWait wait;
    PageUtils pageUtils;

    public AdminPage(AppiumDriver driver, Properties config) {
        this.driver = driver;
        this.config = config;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.pageUtils = new PageUtils(driver, config);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    private static By adminburgerMenuButtonNative = By.className("android.widget.Button");
    private static By adminburgerMenuButtonWeb = By.xpath("//*[@id=\"app-root\"]/nav/div[1]/button");

    private By adminPanelNative= By.xpath("//*[contains(@content-desc,'Admin Panel') or contains(@text,'Admin Panel')]");
    private By adminPanelWeb = By.xpath("//*[contains(@text,'Admin Panel')");

    private By manageCoursesNative = By.xpath("//*[contains(@content-desc,'Manage Courses') or contains(@text,'Manage Courses')]");
    private By manageCoursesWeb = By.xpath("//*[@id='app-root']//*[self::button or self::a][contains(normalize-space(.),'Manage Courses')]");

    private By addCourseNative = By.xpath("//*[contains(@content-desc,'Create New Course') or contains(@text,'Create New Course')]");
    private By addCourseWeb = By.xpath("//*[@id='app-root']//*[self::button or self::a][contains(normalize-space(.),'Create New Course') or contains(normalize-space(.),'Add Course')]");

    //Create a caurse elements

    private By courseTitleNative =By.xpath( "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View[1]/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[1]\n");
    private By courseTitleWeb = By.xpath("//input[@placeholder='Course Title *']");

    private By courseDescriptionNative = By.xpath("//android.widget.EditText[@hint='Description *']");
    private By courseDescriptionWeb = By.xpath("//textarea[@placeholder='Description *']");

    private By courseDurationNative = By.xpath("//android.widget.EditText[@hint='Duration']");
    private By courseDurationWeb = By.xpath("//input[@placeholder='Duration']");

    private By coursePriceNative = By.xpath("//android.widget.EditText[@hint='Price (R)']");
    private By coursePriceWeb = By.xpath("//input[@placeholder='Price (R)']");

    private By courseThumbnailNative = By.xpath("//android.widget.EditText[@hint='Thumbnail URL (optional)']");
    private By courseThumbnailWeb = By.xpath("//input[@placeholder='Thumbnail URL (optional)']");

    private By courseMeetingURLNative = By.xpath("//android.widget.EditText[@hint='Meeting URL (optional)']");
    private By courseMeetingURLWeb = By.xpath("//input[@placeholder='Meeting URL (optional)']");

    private By levelDropdownNative = By.xpath("//android.widget.Button[contains(@content-desc,'Level')]");
    private By levelDropdownWeb = By.xpath("//*[@id='app-root']//button[contains(@aria-label,'Level') and contains(normalize-space(.),'Beginner')]");

    private By isPublishedNative = By.xpath("//android.view.View[@content-desc=\"Published\"]\n");
    private By isPublishedWeb = By.xpath("//*[@id='app-root']//label[contains(normalize-space(.),'Published')]/input[@type='checkbox']");

    private By createCourseButtonNative = By.xpath("//android.widget.Button[@content-desc='Create Course']");
    private By createCourseButtonWeb = By.xpath("//*[@id='app-root']//button[contains(normalize-space(.),'Create Course')]");

    private By cancelButtonNative = By.xpath("//android.widget.Button[@content-desc='Cancel']");
    private By cancelButtonWeb = By.xpath("//*[@id='app-root']//button[contains(normalize-space(.),'Cancel')]");

    private By BurgerViewNative=By.xpath("//android.widget.ScrollView/android.view.View[1]");
    private By BurgerViewWeb=By.xpath("//*[@id='app-root']/nav/div[1]");

    private By LogoutButtonNative=By.xpath("//android.widget.Button[@content-desc='Logout']");
    private By LogoutButtonWeb=By.xpath("//*[@id='app-root']//button[contains(normalize-space(.),'Logout')]");





    private WebElement getPageElement(By nativeLocator, By webLocator) {
        String execType = config.getProperty("executionType").trim();
        if (execType.equalsIgnoreCase("nativeApp")) {
            return wait.until(ExpectedConditions.elementToBeClickable(nativeLocator));
        } else if (execType.equalsIgnoreCase("mobileWeb")) {
            return wait.until(ExpectedConditions.elementToBeClickable(webLocator));
        } else {
            throw new RuntimeException("Unsupported executionType: " + execType);
        }
    }

    public void clickLogoutButton() {
        pageUtils.click(LogoutButtonNative, LogoutButtonWeb, "logout_button");
    }

    public void scrollToBurgerMenu() {
        pageUtils.click(BurgerViewNative, BurgerViewWeb, "burger_view");
    }

    public void clickAdminBurgerMenuButton() throws InterruptedException {
        Thread.sleep(2000);
        pageUtils.click(adminburgerMenuButtonNative, adminburgerMenuButtonWeb, "admin_burger_menu");
        pageUtils.scrollUp();
    }

    public void clickAdminPanel() {
        pageUtils.scrollIntoViewByText("Admin Panel");
        pageUtils.click(adminPanelNative, adminPanelWeb, "admin_panel");
    }

    public void clickManageCourses() {
        pageUtils.click(manageCoursesNative, manageCoursesWeb, "manage_courses");
    }

    public void clickAddCourse() {
        pageUtils.click(addCourseNative, addCourseWeb, "add_course");
    }

    public void enterCourseName(String title) {
        pageUtils.type(courseTitleNative, courseTitleWeb, title, "course_title");
    }

    public void enterCourseDescription(String description) {
        pageUtils.type(courseDescriptionNative, courseDescriptionWeb, description, "course_description");
    }

    public void enterCourseDuration(String duration) {
        pageUtils.type(courseDurationNative, courseDurationWeb, duration, "course_duration");
    }

    public void enterCoursePrice(String price) {
        pageUtils.type(coursePriceNative, coursePriceWeb, price, "course_price");
    }

    public void enterCourseThumbnail(String thumbnailURL) {
        pageUtils.type(courseThumbnailNative, courseThumbnailWeb, thumbnailURL, "course_thumbnail");
    }

    public void enterCourseMeetingURL(String meetingURL) {
        pageUtils.type(courseMeetingURLNative, courseMeetingURLWeb, meetingURL, "course_meeting_url");
    }

    public void selectCourseLevel(String level) {
        pageUtils.click(levelDropdownNative, levelDropdownWeb, "open_level_dropdown");

        By levelOptionNative = By.xpath(
                "//*[contains(@text,'" + level + "') or contains(@content-desc,'" + level + "')]"
        );
        By levelOptionWeb = By.xpath(
                "//*[@role='option' and contains(normalize-space(.), '" + level + "')]"
                        + " | //li[contains(normalize-space(.), '" + level + "')]"
                        + " | //*[contains(@class,'option') and contains(normalize-space(.), '" + level + "')]"
        );

        pageUtils.click(levelOptionNative, levelOptionWeb, "select_level_" + level);
    }

    public void setCoursePublished(boolean published) {
        WebElement checkbox = pageUtils.getEment(isPublishedNative, isPublishedWeb);
        boolean isChecked = Objects.equals(checkbox.getAttribute("checked"), "true") || checkbox.isSelected();
        if (published != isChecked) {
            pageUtils.click(checkbox, "toggle_published");
        }
    }

    public void clickSaveCourseButton() {
        pageUtils.click(createCourseButtonNative, createCourseButtonWeb, "create_course");
    }

    public void clickCancelButton() {
        pageUtils.click(cancelButtonNative, cancelButtonWeb, "cancel_course");
    }


}
