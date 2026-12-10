package vn.carstore.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("selenium")
class CarStoreUiTest {
    private WebDriver driver;
    private AuthPage auth;
    private String email;
    private String phone;
    private String testName;
    private final String password = "CarTest88";
    private final String fullName = "Khách Selenium Y4";
    private final String baseUrl = System.getProperty("carstore.baseUrl",
            "http://localhost:8080/car-store").replaceAll("/+$", "");
    private final Path evidence = Path.of("target", "y4-evidence");

    @RegisterExtension
    final AfterTestExecutionCallback captureFailure = context -> {
        if (driver != null && context.getExecutionException().isPresent()) {
            screenshot("FAILED");
        }
    };

    @BeforeEach
    void openBrowser(TestInfo info) throws IOException {
        testName = info.getTestMethod().orElseThrow().getName();
        Files.createDirectories(evidence);
        try (var files = Files.list(evidence)) {
            for (Path file : files.filter(path -> path.getFileName().toString()
                    .startsWith(testName + "-") && path.toString().endsWith(".png")).toList()) {
                Files.delete(file);
            }
        }
        String suffix = UUID.randomUUID().toString().replace("-", "");
        email = "y4-" + suffix + "@example.test";
        phone = new BigInteger(suffix, 16).toString().substring(0, 10);
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("carstore.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000", "--disable-search-engine-choice-screen");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        auth = new AuthPage(driver, baseUrl);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("AUTH-01 · Đăng ký tài khoản mới")
    @Tag("smoke")
    void registerNewCustomer() throws IOException {
        auth.register(fullName, phone, email, password);
        assertTrue(auth.registrationMessage().contains("Đăng ký thành công"));
        assertFalse(driver.getCurrentUrl().contains("/home"));
        screenshot("AUTH-01-registered");
    }

    @Test
    @DisplayName("AUTH-05 · Đăng nhập đúng và xem hồ sơ")
    @Tag("smoke")
    void loginWithCorrectPassword() throws IOException {
        auth.register(fullName, phone, email, password);
        auth.login(email, password);
        assertEquals(fullName, auth.profileName());
        screenshot("AUTH-05-profile");
    }

    @Test
    @DisplayName("AUTH-06 · Sai mật khẩu và bảo vệ trang cá nhân")
    void rejectIncorrectPassword() throws IOException {
        auth.register(fullName, phone, email, password);
        auth.login(email, "WrongPassword88");
        assertTrue(auth.loginError().contains("không đúng"));
        screenshot("AUTH-06-error");
        driver.get(baseUrl + "/my-orders");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/login?redirect="));
        screenshot("AUTH-06-protected");
    }

    @Test
    @DisplayName("CART-01..04 · Thêm, xem, sửa và xóa giỏ hàng")
    @Tag("smoke")
    void createReadUpdateDeleteCart() throws IOException {
        auth.register(fullName, phone, email, password);
        auth.login(email, password);
        assertEquals(fullName, auth.profileName());
        CartPage cart = new CartPage(driver, baseUrl);
        String title = cart.addVehicle(System.getProperty("carstore.vehicleId", "1"));
        assertEquals(1, cart.lineCount());
        assertEquals(1, cart.quantity());
        screenshot("CART-01-created");

        cart.reload();
        assertTrue(cart.contents().toLowerCase().contains(title.toLowerCase()));
        assertEquals(1, cart.quantity());
        BigInteger price = new BigInteger(cart.lineTotal());
        assertTrue(price.signum() > 0);
        screenshot("CART-02-read");

        cart.updateQuantity(3);
        cart.reload();
        assertEquals(1, cart.lineCount());
        assertEquals(3, cart.quantity());
        assertEquals(price.multiply(BigInteger.valueOf(3)).toString(), cart.lineTotal());
        screenshot("CART-03-updated");

        cart.remove();
        cart.reload();
        assertEquals(0, cart.lineCount());
        assertEquals("0", cart.counter());
        assertTrue(cart.contents().contains("Giỏ hàng đang trống"));
        screenshot("CART-04-deleted");
    }

    @Test
    @DisplayName("AUTH-02 · Từ chối mật khẩu 7 ký tự")
    void rejectShortRegistrationPassword() throws IOException {
        auth.submitRegistration(fullName, phone, email, "CarTe77", "CarTe77");
        assertTrue(driver.getCurrentUrl().endsWith("/register"));
        assertFalse(auth.passwordValidationMessage().isBlank());
        screenshot("AUTH-02-password-too-short");

        auth.login(email, "CarTe77");
        assertTrue(auth.loginError().contains("không đúng"));
        screenshot("AUTH-02-account-not-created");
    }

    @Test
    @DisplayName("AUTH-03 · Từ chối xác nhận mật khẩu khác")
    void rejectMismatchedRegistrationPasswords() throws IOException {
        auth.submitRegistration(fullName, phone, email, password, "Different88");
        assertTrue(auth.registrationError().contains("Thông tin chưa hợp lệ"));
        screenshot("AUTH-03-password-mismatch");

        auth.login(email, password);
        assertTrue(auth.loginError().contains("không đúng"));
        screenshot("AUTH-03-account-not-created");
    }

    @Test
    @DisplayName("AUTH-04a · Từ chối email đã có tài khoản")
    void rejectDuplicateEmail() throws IOException {
        auth.register(fullName, phone, email, password);
        auth.submitRegistration("Khách đăng ký trùng", "0" + phone, email,
                "AnotherPass88", "AnotherPass88");
        assertTrue(auth.registrationError().contains("đã có tài khoản"));
        screenshot("AUTH-04a-duplicate-email");

        auth.login(email, password);
        assertEquals(fullName, auth.profileName());
        screenshot("AUTH-04a-original-account");
    }

    @Test
    @DisplayName("AUTH-04b · Từ chối điện thoại đã có tài khoản")
    void rejectDuplicatePhone() throws IOException {
        auth.register(fullName, phone, email, password);
        String differentEmail = "other-" + email;
        auth.submitRegistration("Khách đăng ký trùng", phone, differentEmail,
                "AnotherPass88", "AnotherPass88");
        assertTrue(auth.registrationError().contains("đã có tài khoản"));
        screenshot("AUTH-04b-duplicate-phone");

        auth.login(differentEmail, "AnotherPass88");
        assertTrue(auth.loginError().contains("không đúng"));
        auth.login(email, password);
        assertEquals(fullName, auth.profileName());
        screenshot("AUTH-04b-original-account");
    }

    private void screenshot(String step) throws IOException {
        Files.createDirectories(evidence);
        Path file = evidence.resolve(testName + "-" + step + ".png");
        Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
    }
}
