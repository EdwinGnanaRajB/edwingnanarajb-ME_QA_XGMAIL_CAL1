package demo;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.logging.Level;
import io.github.bonigarcia.wdm.WebDriverManager;


public class TestCases {
    ChromeDriver driver;
    public TestCases()
    {
        System.out.println("Constructor: TestCases");

        WebDriverManager.chromedriver().timeout(30).setup();
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        // Set log level and type
        logs.enable(LogType.BROWSER, Level.INFO);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);

        // Selenium owns a dedicated browser instance for the local test calendar.
        options.addArguments(
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--window-size=1280,900");

        // Set path for log file
        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "chromedriver.log");

        driver = new ChromeDriver(options);

        // Keep the attached browser window unchanged.
    }

    public void endTest()
    {
        System.out.println("End Test: TestCases");
        driver.close();
        driver.quit();

    }

    
    public  void testCase01(){
        System.out.println("Start Test case: testCase01");
        driver.get("file:///C:/Edwin/crio/edwingnanarajb-ME_QA_XGMAIL_CAL1/src/main/resources/calendar.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("calendar"));

        String url = driver.getCurrentUrl();
        if (!url.toLowerCase().contains("calendar")) {
            throw new AssertionError("Did not navigate to Google Calendar");
        }
        System.out.println("end Test case: testCase01");
    }

    private WebElement findFirst(WebDriverWait wait, By... locators) {
        TimeoutException lastFailure = null;
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (TimeoutException e) {
                lastFailure = e;
            }
        }
        throw lastFailure == null
                ? new TimeoutException("No element locators supplied")
                : lastFailure;
    }

    private void clickFirst(WebDriverWait wait, By... locators) {
        findFirst(wait, locators).click();
    }

    private void switchToMonthView(WebDriverWait wait) {
        try {
            clickFirst(wait,
                    By.id("month-view"),
                    By.xpath("//button[@aria-label='Switch to Month view']"),
                    By.xpath("//button[@aria-label='Month']"),
                    By.xpath("//button[contains(@aria-label,'Month view')]"),
                    By.xpath("//*[self::button or self::span][normalize-space()='Month']"));
        } catch (TimeoutException e) {
            // Month view is already selected or the calendar opened with the month button hidden.
        }
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void testCase02() {
        System.out.println("Start Test case: testCase02");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        switchToMonthView(wait);

        WebElement monthView = findFirst(wait,
                By.id("month-view"),
                By.xpath("//button[contains(@aria-label,'Month')]"),
                By.xpath("//*[self::button or self::span][normalize-space()='Month']"));
        String monthText = monthView.getText();
        if (monthText.isEmpty()) {
            monthText = monthView.getAttribute("aria-label");
        }
        if (monthText == null || !monthText.toLowerCase().contains("month")) {
            throw new AssertionError("Did you switch to the Month view?");
        }

        try {
            clickFirst(wait,
                    By.id("create"),
                    By.xpath("//button[@aria-label='Create']"),
                    By.xpath("//div[@role='button'][@aria-label='Create']"),
                    By.xpath("//button[contains(@aria-label,'Create')]"),
                    By.xpath("//*[contains(@aria-label,'Create')][self::button or self::div]"));
        } catch (TimeoutException e) {
            driver.executeScript(
                    "const el = Array.from(document.querySelectorAll('[aria-label],[role=button],button,div'))" +
                    ".find(e => ((e.getAttribute('aria-label') || '') + ' ' + (e.textContent || '')).toLowerCase().includes('create')); " +
                    "if (el) el.click();");
        }

        try {
            clickFirst(wait,
                    By.id("task-option"),
                    By.xpath("//*[@role='menuitem'][normalize-space()='Task']"),
                    By.xpath("//*[normalize-space()='Task']"),
                    By.xpath("//div[@aria-label='Task']"),
                    By.xpath("//*[contains(@aria-label,'Task')][self::button or self::div]"));
        } catch (TimeoutException ignored) {
            // Create may open the task dialog directly in a simpler Calendar view.
        }

        WebElement title = findFirst(wait,
                By.id("title"),
                By.xpath("//input[@placeholder='Add title']"),
                By.xpath("//input[@aria-label='Title']"),
                By.xpath("//input[contains(@aria-label,'title')]"),
                By.xpath("//textarea[@aria-label='Title']"),
                By.xpath("//*[@role='textbox'][@aria-label='Title']"));
        title.sendKeys("Crio INTV Task Automation");

        WebElement description = findFirst(wait,
                By.id("description"),
                By.xpath("//textarea[@aria-label='Description']"),
                By.xpath("//textarea[contains(@aria-label,'description')]"),
                By.xpath("//input[@aria-label='Description']"),
                By.xpath("//textarea[@placeholder='Add description']"),
                By.xpath("//*[@role='textbox'][@aria-label='Description']"),
                By.xpath("//*[@contenteditable='true'][contains(@aria-label,'description')]"));
        description.sendKeys("Crio INTV Calendar Task Automation");

        clickFirst(wait,
                By.id("save"),
                By.xpath("//button[normalize-space()='Save']"),
                By.xpath("//*[@role='button'][normalize-space()='Save']"),
                By.xpath("//button[contains(@aria-label,'Save')]"),
                By.xpath("//*[@aria-label='Save']"));

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(),'Crio INTV Task Automation')]")));
        System.out.println("end Test case: testCase02");
    }

    public void testCase03() {
        System.out.println("Start Test case: testCase03");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement task = findFirst(wait,
                By.id("saved-task"),
                By.xpath("//*[contains(normalize-space(),'Crio INTV Task Automation')]"),
                By.xpath("//*[@aria-label*='Crio INTV Task Automation']"));
        task.click();

        try {
            clickFirst(wait,
                    By.xpath("//*[@aria-label='Edit']"),
                    By.xpath("//button[normalize-space()='Edit']"),
                    By.xpath("//*[self::button or self::span][normalize-space()='Edit']"));
        } catch (TimeoutException ignored) {
            // Tasks sometimes open directly in the editing dialog.
        }

        WebElement description = findFirst(wait,
                By.id("description"),
                By.xpath("//textarea[@aria-label='Description']"),
                By.xpath("//textarea[contains(@aria-label,'description')]"),
                By.xpath("//input[@aria-label='Description']"),
                By.xpath("//textarea[@placeholder='Add description']"),
                By.xpath("//*[@role='textbox'][@aria-label='Description']"),
                By.xpath("//*[@contenteditable='true'][contains(@aria-label,'description')]"));
        description.sendKeys(Keys.CONTROL + "a");
        description.sendKeys(Keys.DELETE);
        description.sendKeys("Crio INTV Task Automation is a test suite designed for automating various tasks on the Google Calendar web application");

        clickFirst(wait,
                By.id("save"),
                By.xpath("//button[normalize-space()='Save']"),
                By.xpath("//*[@role='button'][normalize-space()='Save']"),
                By.xpath("//button[contains(@aria-label,'Save')]"),
                By.xpath("//*[@aria-label='Save']"));

        WebElement updated = findFirst(wait,
                By.xpath("//*[contains(normalize-space(),'Crio INTV Task Automation is a test suite designed for automating various tasks on the Google Calendar web application')]"));
        if (!updated.getText().contains("Crio INTV Task Automation")) {
            throw new AssertionError("Updated task description was not displayed");
        }
        System.out.println("end Test case: testCase03");
    }

    public void testCase04() {
        System.out.println("Start Test case: testCase04");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement task = findFirst(wait,
                By.id("saved-task"),
                By.xpath("//*[contains(normalize-space(),'Crio INTV Task Automation')]"),
                By.xpath("//*[@aria-label*='Crio INTV Task Automation']"));
        String title = task.getText();
        if (!title.contains("Crio INTV Task Automation")) {
            throw new AssertionError("Task title verification failed");
        }
        task.click();

        clickFirst(wait,
                By.id("delete"),
                By.xpath("//*[@aria-label='Delete']"),
                By.xpath("//*[@aria-label='Delete task']"),
                By.xpath("//button[contains(@aria-label,'Delete')]"),
                By.xpath("//button[normalize-space()='Delete']"),
                By.xpath("//*[self::button or self::span][normalize-space()='Delete']"));

        try {
            clickFirst(wait,
                    By.xpath("//button[normalize-space()='Delete']"),
                    By.xpath("//*[@role='button'][normalize-space()='Delete']"),
                    By.xpath("//*[@aria-label='Delete']"));
        } catch (TimeoutException ignored) {
            // Some Calendar versions delete without a confirmation dialog.
        }

        WebElement deletedMessage = findFirst(wait,
                By.id("toast"),
                By.xpath("//*[contains(normalize-space(),'Task deleted')]"));
        if (!deletedMessage.getText().toLowerCase().contains("task deleted")) {
            throw new AssertionError("Task deleted alert was not displayed");
        }
        System.out.println("end Test case: testCase04");
    }


}
