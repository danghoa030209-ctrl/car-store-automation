package vn.carstore.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AuthPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public AuthPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void register(String name, String phone, String email, String password) {
        submitRegistration(name, phone, email, password, password);
        wait.until(ExpectedConditions.urlContains("/login?registered=1"));
    }

    public void submitRegistration(String name, String phone, String email, String password,
                                   String confirmation) {
        driver.get(baseUrl + "/register");
        String form = "form[action$='/register']";
        fill(form, "fullName", name);
        fill(form, "phone", phone);
        fill(form, "email", email);
        fill(form, "password", password);
        fill(form, "confirmPassword", confirmation);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(form + " button"))).click();
    }

    public String registrationError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".register-form .store-alert.error"))).getText();
    }

    public String passwordValidationMessage() {
        return driver.findElement(By.cssSelector(".register-form [name='password']"))
                .getDomProperty("validationMessage");
    }

    public void login(String email, String password) {
        driver.get(baseUrl + "/login");
        String form = "form[action$='/login']";
        fill(form, "email", email);
        fill(form, "password", password);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(form + " button"))).click();
    }

    public String registrationMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".store-alert.success"))).getText();
    }

    public String loginError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".switch-auth-form .store-alert.error"))).getText();
    }

    public String profileName() {
        wait.until(ExpectedConditions.urlContains("/home"));
        driver.get(baseUrl + "/profile");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.name("fullName"))).getAttribute("value");
    }

    private void fill(String form, String name, String value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(form + " [name='" + name + "']")));
        input.clear();
        input.sendKeys(value);
    }
}
