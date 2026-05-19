package utils;

import java.io.ByteArrayInputStream;

import org.openqa.selenium.remote.UnreachableBrowserException;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import com.leafBot.selenium.api.base.DriverInstance;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;

public abstract class Reporter extends DriverInstance {

    public String testcaseName, testDescription, authors, category, dataFileName, dataFileType, excelFileName;

 //   @BeforeSuite(alwaysRun = true)
//    public synchronized void startReport() {
//    }
//
//    @BeforeClass(alwaysRun = true)
//    public synchronized void startTestCase() {
//    }
//
//    public synchronized void setNode() {
//    }

    public abstract byte[] takeSnap();

    @Step("{desc}")
    public void reportStep(String desc, String status, boolean bSnap) {
        if (bSnap && !(status.equalsIgnoreCase("INFO") || status.equalsIgnoreCase("skipped"))) {
            attachScreenshot("Step Screenshot", takeSnap());
        }

        if (status.equalsIgnoreCase("pass")) {
            Allure.step(desc);
        } else if (status.equalsIgnoreCase("fail")) {
            Allure.step(desc);
            throw new RuntimeException("See Allure report for details.");
        } else if (status.equalsIgnoreCase("warning")) {
            Allure.step("WARNING: " + desc);
        } else if (status.equalsIgnoreCase("skipped")) {
            Allure.step("SKIPPED: " + desc);
        } else {
            Allure.step(desc);
        }
    }

    public void reportStep(String desc, String status) {
        reportStep(desc, status, true);
    }

    public void attachScreenshot(String attachmentName, byte[] screenshot) {
        if (screenshot != null && screenshot.length > 0) {
            Allure.addAttachment(attachmentName, new ByteArrayInputStream(screenshot));
        }
    }

    public static void reportStatus(String desc, String status) {
        if (status.equalsIgnoreCase("FAIL")) {
            Allure.step(desc);
            throw new RuntimeException("See Allure report for details.");
        }
        Allure.step(desc);
    }

    @AfterSuite(alwaysRun = true)
    public synchronized void endResult() {
        try {
            if (getDriver() != null) {
                getDriver().quit();
            }
        } catch (UnreachableBrowserException e) {
        }
    }

}
