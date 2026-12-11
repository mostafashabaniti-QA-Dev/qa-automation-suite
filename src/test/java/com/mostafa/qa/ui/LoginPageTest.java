package com.mostafa.qa.ui;

import com.mostafa.qa.support.LocalPageServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Selenium tests for the login form in {@code src/test/resources/web/login.html}.
 *
 * <p>Requires Google Chrome on the machine. Selenium Manager downloads the
 * matching driver on the first run, so this suite needs network once.</p>
 *
 * <p>Excluded from the default build; run it with {@code mvn test -Pui}.</p>
 */
@Tag("ui")
@DisplayName("Login page")
class LoginPageTest {

    private static LocalPageServer pageServer;
    private static String loginUrl;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    static void startPageServer() throws Exception {
        pageServer = LocalPageServer.serving("login.html");
        loginUrl = pageServer.urlFor("login.html");
    }

    @AfterAll
    static void stopPageServer() {
        pageServer.close();
    }

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(loginUrl);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("valid credentials show the welcome message")
    void loginWithValidCredentialsSucceeds() {
        type("username", "tester");
        type("password", "Passw0rd!");
        submit();

        wait.until(ExpectedConditions.textToBe(By.id("message"), "Welcome, tester"));

        WebElement message = driver.findElement(By.id("message"));
        assertEquals("Welcome, tester", message.getText());
        assertTrue(message.getAttribute("class").contains("success"),
                "expected the success style on the result message");
    }

    @Test
    @DisplayName("an empty password shows the required-field message")
    void loginWithEmptyPasswordIsRejected() {
        type("username", "tester");
        submit();

        wait.until(ExpectedConditions.textToBe(By.id("message"), "Username and password are required"));

        assertEquals("Username and password are required", driver.findElement(By.id("message")).getText());
    }

    @Test
    @DisplayName("a wrong password shows the invalid-credentials message")
    void loginWithWrongPasswordIsRejected() {
        type("username", "tester");
        type("password", "wrong-password");
        submit();

        wait.until(ExpectedConditions.textToBe(By.id("message"), "Invalid username or password"));

        assertEquals("Invalid username or password", driver.findElement(By.id("message")).getText());
    }

    private void type(String fieldId, String value) {
        WebElement field = driver.findElement(By.id(fieldId));
        field.clear();
        field.sendKeys(value);
    }

    private void submit() {
        driver.findElement(By.id("submit")).click();
    }
}
