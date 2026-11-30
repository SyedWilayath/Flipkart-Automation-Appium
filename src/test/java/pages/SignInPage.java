package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import utils.WaitUtils;

import java.util.List;

public class SignInPage {
    private AndroidDriver driver;

    @FindBy(xpath = "//android.widget.TextView[@text='Sign in / Sign up'] | //*[@text='Sign in / Sign up']")
    private WebElement signInSignUpButton;

    @FindBy(id = "com.imdb.mobile:id/signin_existing_account_button")
    private WebElement signInExistingAccountButton;

    @FindBy(id = "com.imdb.mobile:id/main_page_with_tabs_refmarker_holder")
    private WebElement mainPageContainer;

    @FindBy(xpath = "//*[@resource-id='com.imdb.mobile:id/main_page_with_tabs_refmarker_holder']//android.widget.TextView[1] | //android.widget.TextView[contains(@text, 'Sign in') or contains(@text, 'Welcome')]")
    private WebElement pageHeader;

    @FindBy(xpath = "//*[contains(@text, 'Facebook') or contains(@content-desc, 'Facebook')]")
    private WebElement facebookOption;

    @FindBy(xpath = "//*[contains(@text, 'Sign in with Facebook unavailable') or contains(@text, 'unavailable')]")
    private WebElement facebookUnavailableMessage;

    public SignInPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void clickSignInSignUp() {
        WaitUtils.waitForClickable(driver, signInSignUpButton).click();
    }

    public void clickSignInExistingAccount() {
        WaitUtils.waitForClickable(driver, signInExistingAccountButton).click();
    }

    public boolean isPageLoaded() {
        return WaitUtils.waitForVisibility(driver, mainPageContainer).isDisplayed();
    }

    public String getPageHeader() {
        return WaitUtils.waitForVisibility(driver, pageHeader).getText();
    }

    public void clickFacebookSignIn() {
        WaitUtils.waitForClickable(driver, facebookOption).click();
    }

    public String getUnavailableMessage() {
        return WaitUtils.waitForVisibility(driver, facebookUnavailableMessage).getText();
    }

    public boolean isFacebookUnavailableDisplayed() {
        try {
            return WaitUtils.waitForVisibility(driver, facebookUnavailableMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isFacebookSignInPresent() {
        List<WebElement> facebookElements = driver.findElements(By.xpath(
                "//*[contains(@text, 'Facebook') or contains(@content-desc, 'Facebook') or contains(@resource-id, 'facebook')]"));
        return !facebookElements.isEmpty() && facebookElements.get(0).isDisplayed();
    }

    public List<WebElement> getSignInLinks() {
        return driver.findElements(By.xpath("//*[@resource-id='com.imdb.mobile:id/main_page_with_tabs_refmarker_holder']//android.widget.Button | //*[@resource-id='com.imdb.mobile:id/main_page_with_tabs_refmarker_holder']//android.widget.TextView"));
    }
}
