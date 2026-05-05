package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.PageUtils;

import java.time.Duration;
import java.util.Properties;

public class LoginPage {

    AppiumDriver driver;
    Properties config;
    WebDriverWait wait;
    PageUtils pageUtils;

    public LoginPage(AppiumDriver driver, Properties config) {
        this.driver = driver;
        this.config = config;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.pageUtils = new PageUtils(driver, config);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }
    //Elementts

    private static By burgerMenuButtonNative = By.className("android.widget.Button");
    private static By burgerMenuButtonWeb = By.xpath("//*[@id='app-root']/nav/div[1]/button");

    private By signInButtonNative = By.xpath("//android.widget.Button[@content-desc='Login / Sign Up']");
    private By signInButtonWeb = By.xpath("//*[@id='app-root']/nav/div[2]/div[5]/button/span[2]");

    private By emailFieldNative = By.xpath("(//android.widget.EditText)[1]");
    private By emailFieldWeb = By.id("login-email");

    private By passwordFieldNative = By.xpath("(//android.widget.EditText)[2]");
    private By passwordFieldWeb = By.id("login-password");

    private By loginButtonNative = By.xpath("//android.widget.Button[@content-desc='Login']");
    private By loginButtonWeb = By.id("login-submit");

    //Methods
    public void clickBurgerMenuButton() {
        pageUtils.click(burgerMenuButtonNative, burgerMenuButtonWeb, "burger_menu");
    }

    public void clickSignInButton() {
        pageUtils.click(signInButtonNative, signInButtonWeb, "sign_in");
    }

    public void enterEmail(String email) {
        pageUtils.type(emailFieldNative, emailFieldWeb, email, "enter_email");
    }

    public void enterPassword(String password) {
        pageUtils.type(passwordFieldNative, passwordFieldWeb, password, "enter_password");
    }

    public void clickLoginButton() {
        pageUtils.click(loginButtonNative, loginButtonWeb, "login_button");
    }
}
