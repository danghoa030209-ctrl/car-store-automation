package vn.carstore.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;
    private final By quantity = By.cssSelector(".quantity-form [name='quantity']");

    public CartPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public String addVehicle(String vehicleId) {
        driver.get(baseUrl + "/car?id=" + vehicleId);
        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("main h1"))).getText();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form[action$='/cart'] button"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(quantity));
        return title;
    }

    public void reload() {
        driver.get(baseUrl + "/cart");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".cart-main")));
    }

    public int quantity() {
        return Integer.parseInt(wait.until(ExpectedConditions.visibilityOfElementLocated(quantity))
                .getAttribute("value"));
    }

    public int lineCount() {
        return driver.findElements(By.cssSelector(".quantity-form")).size();
    }

    public String contents() {
        return driver.findElement(By.cssSelector(".cart-main")).getText();
    }

    public String lineTotal() {
        return driver.findElement(By.cssSelector(".line-total strong")).getText().replaceAll("[^0-9]", "");
    }

    public void updateQuantity(int value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(quantity));
        input.clear();
        input.sendKeys(Integer.toString(value));
        driver.findElement(By.cssSelector(".quantity-form button")).click();
        wait.until(ExpectedConditions.stalenessOf(input));
        wait.until(ExpectedConditions.attributeToBe(quantity, "value", Integer.toString(value)));
    }

    public void remove() {
        WebElement button = driver.findElement(By.cssSelector(".remove-form button"));
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".cart-main .empty")));
    }

    public String counter() {
        return driver.findElement(By.cssSelector(".cart-count strong")).getText();
    }
}
