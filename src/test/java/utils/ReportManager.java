package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ReportManager {
    private static ExtentReports extent;

    private ReportManager() {
    }

    public static ExtentReports getInstance() {
        if (extent == null) {
            synchronized (ReportManager.class) {
                if (extent == null) {
                    String reportPath = ConfigReader.get("report.path");
                    if (reportPath == null || reportPath.isEmpty()) {
                        reportPath = "reports/ExtentReport.html";
                    }
                    ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
                    sparkReporter.config().setTheme(Theme.STANDARD);
                    sparkReporter.config().setDocumentTitle("IMDb Mobile Automation Report");
                    sparkReporter.config().setReportName("IMDb Test Execution");
                    extent = new ExtentReports();
                    extent.attachReporter(sparkReporter);
                    extent.setSystemInfo("OS", System.getProperty("os.name"));
                    extent.setSystemInfo("Java", System.getProperty("java.version"));
                }
            }
        }
        return extent;
    }
}
