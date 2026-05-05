package tests;

import org.testng.annotations.Test;
import utilities.PageUtils;

public class LoginPageTest extends BaseTest {

    @Test
    public void LoginPageElement() throws InterruptedException {
        loginPage.clickBurgerMenuButton();
        //Thread.sleep(2000); // Adding a short wait to ensure the menu is fully loaded before taking a screenshot
      //  ScreenshotUtils.captureScreenshot(driver, "Burger Menu Clicked");
        loginPage.clickSignInButton();
       // ScreenshotUtils.captureScreenshot(driver, "Sign In Page");
        loginPage.enterEmail(config.getProperty("email"));
     //   ScreenshotUtils.captureScreenshot(driver, "Email Entered");
        loginPage.enterPassword(config.getProperty("password"));
     //   ScreenshotUtils.captureScreenshot(driver, "Password Entered");
        loginPage.clickLoginButton();
    //    ScreenshotUtils.captureScreenshot(driver, "Login Submitted");


    }

    @Test(dependsOnMethods = "LoginPageElement")
    public void AddCourse() throws InterruptedException {
        Thread.sleep(2000);
        adminPage.clickAdminBurgerMenuButton();
        Thread.sleep(2000);
        adminPage.clickAdminPanel();
        adminPage.clickManageCourses();
        adminPage.clickAddCourse();
    }

    @Test(dependsOnMethods = "AddCourse")
    public void AddCourseDetails() throws InterruptedException {

        adminPage.enterCourseName(config.getProperty("CourseTitle"));
        adminPage.enterCourseDescription(config.getProperty("Description"));
        adminPage.enterCourseDuration(config.getProperty("Duration"));
        adminPage.selectCourseLevel(config.getProperty("Level"));
        adminPage.enterCoursePrice(config.getProperty("Price"));
        adminPage.enterCourseMeetingURL("https://meet.google.com/abc-defg-hij");
        adminPage.enterCourseThumbnail("https://example.com/thumbnail.jpg");
        adminPage.setCoursePublished(true);
        adminPage.clickSaveCourseButton();
        adminPage.scrollToBurgerMenu();
        adminPage.clickLogoutButton();

    }

}
