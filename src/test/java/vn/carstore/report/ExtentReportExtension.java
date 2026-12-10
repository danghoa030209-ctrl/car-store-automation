package vn.carstore.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Optional;

public class ExtentReportExtension implements TestWatcher {
    private static final ExtentReports REPORT = createReport();

    private static ExtentReports createReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/index.html");
        spark.config().setDocumentTitle("Car Store · Kết quả kiểm thử");
        spark.config().setReportName("JUnit và Selenium Car Store");
        ExtentReports report = new ExtentReports();
        report.attachReporter(spark);
        report.setSystemInfo("Java", System.getProperty("java.version"));
        report.setSystemInfo("Hệ điều hành", System.getProperty("os.name"));
        return report;
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        record(context, Status.PASS, null);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        record(context, Status.FAIL, cause);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        record(context, Status.SKIP, cause);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        synchronized (REPORT) {
            REPORT.createTest(context.getDisplayName()).skip(reason.orElse("Test bị vô hiệu hóa."));
            REPORT.flush();
        }
    }

    private void record(ExtensionContext context, Status status, Throwable cause) {
        synchronized (REPORT) {
            ExtentTest test = REPORT.createTest(context.getDisplayName());
            test.assignCategory(context.getTags().toArray(String[]::new));
            test.info(context.getRequiredTestClass().getName() + "." + context.getRequiredTestMethod().getName());
            if (cause == null) {
                test.log(status, "Các assertion đã đạt.");
            } else {
                test.log(status, cause);
            }
            Path evidence = Path.of("target", "y4-evidence");
            if (Files.isDirectory(evidence)) {
                try (var files = Files.list(evidence)) {
                    for (Path file : files.filter(path -> path.getFileName().toString()
                            .startsWith(context.getRequiredTestMethod().getName() + "-"))
                            .filter(path -> path.toString().endsWith(".png")).sorted().toList()) {
                        String image = Base64.getEncoder().encodeToString(Files.readAllBytes(file));
                        test.info(file.getFileName().toString(),
                                MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
                    }
                } catch (IOException error) {
                    test.warning("Không đọc được ảnh minh chứng: " + error.getMessage());
                }
            }
            REPORT.flush();
        }
    }
}
