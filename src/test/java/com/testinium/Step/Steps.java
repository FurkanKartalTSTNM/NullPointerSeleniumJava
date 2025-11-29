package com.testinium.Step;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.sql.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.testinium.base.BaseTest;
import com.testinium.model.ElementInfo;
import org.apache.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Steps.
 */

public class Steps extends BaseTest {

    /**
     * The Web driver.
     */
    public WebDriver webDriver;
    /**
     * The Actions.
     */
    public Actions actions;
    /**
     * The Web driver wait.
     */
    public WebDriverWait webDriverWait;

    /**
     * The constant JDBC_DRIVER.
     */
    static final String JDBC_DRIVER = "oracle.jdbc.driver.OracleDriver";
    /**
     * The Db url.
     */
    static final String DB_URL = "db_url";
    /**
     * The User.
     */
    static final String USER = "db_user";
    /**
     * The Pass.
     */
    static final String PASS = "db_pass";
    /**
     * The Connection.
     */
    Connection connection = null;
    /**
     * The Statement.
     */
    Statement statement = null;
    private final int timeOut = 30;
    private final int sleepTime = 150;

    long pollingEveryValue;
    /**
     * The constant DEFAULT_MAX_ITERATION_COUNT.
     */
    public static int DEFAULT_MAX_ITERATION_COUNT = 150;
    /**
     * The constant DEFAULT_MILLISECOND_WAIT_AMOUNT.
     */
    public static int DEFAULT_MILLISECOND_WAIT_AMOUNT = 100;

    /**
     * The Logger.
     */
    protected Logger logger = Logger.getLogger(getClass());
    private static final String DEFAULT_DIRECTORY_PATH = "elementValues";
    /**
     * The Element map list.
     */
    ConcurrentMap<String, Object> elementMapList = new ConcurrentHashMap<>();
    /**
     * The Users.
     */
    Map<String, String> users = new HashMap<>();

    WebDriverWait wait = new WebDriverWait(driver, 10);

    /**
     * Instantiates a new Steps.
     */
    public Steps() {
        initMap(getFileList());
        this.webDriver = BaseTest.getWebDriver();
        this.actions = new Actions(this.webDriver);
        this.webDriverWait = new WebDriverWait(webDriver, timeOut, sleepTime);
    }


    /**
     * Javascriptclicker.
     *
     * @param element the element
     */
    public void javascriptclicker(WebElement element) {
        JavascriptExecutor executor = (JavascriptExecutor) webDriver;
        executor.executeScript("arguments[0].click();", element);
    }

    /**
     * Find element web element.
     *
     * @param key the key
     * @return the web element
     */
    WebElement findElement(String key) {
        By infoParam = getElementInfoToBy(findElementInfoByKey(key));
        WebDriverWait webDriverWait = new WebDriverWait(driver, 60);
        WebElement webElement = webDriverWait
                .until(ExpectedConditions.presenceOfElementLocated(infoParam));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center', inline: 'center'})",
                webElement);
        return webElement;
    }

    /**
     * Find elements list.
     *
     * @param key the key
     * @return the list
     */
    List<WebElement> findElements(String key) {
        ElementInfo elementInfo = findElementInfoByKey(key);
        By infoParam = getElementInfoToBy(elementInfo);
        return webDriver.findElements(infoParam);
    }

    /**
     * Gets element info to by.
     *
     * @param elementInfo the element info
     * @return the element info to by
     */
    public static By getElementInfoToBy(ElementInfo elementInfo) {
        By by = null;
        if (elementInfo.getType().equals("css")) {
            by = By.cssSelector(elementInfo.getValue());
        } else if (elementInfo.getType().equals(("name"))) {
            by = By.name(elementInfo.getValue());
        } else if (elementInfo.getType().equals("id")) {
            by = By.id(elementInfo.getValue());
        } else if (elementInfo.getType().equals("xpath")) {
            by = By.xpath(elementInfo.getValue());
        } else if (elementInfo.getType().equals("linkText")) {
            by = By.linkText(elementInfo.getValue());
        } else if (elementInfo.getType().equals(("partialLinkText"))) {
            by = By.partialLinkText(elementInfo.getValue());
        }
        return by;
    }

    /**
     * Init map.
     *
     * @param fileList the file list
     */
    public void initMap(File[] fileList) {
        Type elementType = new TypeToken<List<ElementInfo>>() {
        }.getType();
        Gson gson = new Gson();
        List<ElementInfo> elementInfoList = null;
        for (File file : fileList) {
            try {
                elementInfoList = gson
                        .fromJson(new FileReader(file), elementType);
                elementInfoList.parallelStream()
                        .forEach(elementInfo -> elementMapList.put(elementInfo.getKey(), elementInfo));
            } catch (FileNotFoundException e) {
                logger.warn("{} not found", e);
            }
        }
    }

    /**
     * Get file list file [ ].
     *
     * @return the file [ ]
     */
    public File[] getFileList() {
        File[] fileList = new File(
                this.getClass().getClassLoader().getResource(DEFAULT_DIRECTORY_PATH).getFile())
                .listFiles(pathname -> !pathname.isDirectory() && pathname.getName().endsWith(".json"));
        if (fileList == null) {
            logger.warn(
                    "File Directory Is Not Found! Please Check Directory Location. Default Directory Path = {}" +
                            DEFAULT_DIRECTORY_PATH);
            throw new NullPointerException();
        }
        return fileList;
    }

    /**
     * Find element info by key element info.
     *
     * @param key the key
     * @return the element info
     */
    public ElementInfo findElementInfoByKey(String key) {
        return (ElementInfo) elementMapList.get(key);
    }

    /**
     * Save value.
     *
     * @param key   the key
     * @param value the value
     */
    public void saveValue(String key, String value) {
        elementMapList.put(key, value);
    }

    /**
     * Gets value.
     *
     * @param key the key
     * @return the value
     */
    public String getValue(String key) {
        return elementMapList.get(key).toString();
    }

    /**
     * Find element with key web element.
     *
     * @param key the key
     * @return the web element
     */
    public WebElement findElementWithKey(String key) {
        return findElement(key);
    }

    /**
     * Query execute.
     *
     * @param q the q
     */
    public void queryExecute(String q) {
        try {
            logger.info(q + " query execute");

            if (q.contains("CREATE") || q.contains("UPDATE") || q.contains("INSERT") || q.contains("DROP")) {
                statement.executeUpdate(q);
            } else {
                ResultSet resultSet = statement.executeQuery(q);
                resultSet.first();
                users.put("mail", resultSet.getString("mail"));
                users.put("password", resultSet.getString("password"));
                resultSet.close();
            }
            logger.info("EXECUTED QUERY: " + q);
        } catch (SQLException throwables) {
            logger.info(throwables.getMessage());
        }

    }

    /**
     * Close jdbc connection.
     */
    public void closeJdbcConnection() {
        try {
            connection.close();
            statement.close();
            logger.info("close JDBC connection");
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    /**
     * Write users.
     */
    public void writeUsers() {
        logger.info("Mail: " + users.get("mail") + " Password: " + users.get("password"));
    }

    /**
     * Check element exists then click.
     *
     * @param key the key
     */
    public void checkElementExistsThenClick(String key) {
        getElementWithKeyIfExists(key);
        clickElement(key);
    }

    /**
     * Initialize jdbc connection.
     */
    public void initializeJdbcConnection() {
        try {
            logger.info("************************************  Initializing JDBC_DRIVER  ************************************");
            Class.forName(JDBC_DRIVER);
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            statement = connection.createStatement();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

    public void writeValueToElement(String key, String value) {
        findElement(key).sendKeys(value);
    }

    public void writeSavedValueToElement(String key, String text) {
        findElement(key).sendKeys(users.get(text));
    }

    public void checkIfElementExist(String key) {
        assertTrue(findElement(key).isDisplayed(), "Element is not visible");
    }

    public void clickToElement(String key) {
        if (findElement(key).isDisplayed()) {
            hoverElement(findElement(key));
            clickElement(findElement(key));
        }
    }

    public void waitSeconds(int second) {
        try {
            TimeUnit.SECONDS.sleep(second);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void goToPage(String uri) {
        webDriver.get(uri);
        waitForPageToLoad();

    }

    /**
     * Gets element with key if exists.
     *
     * @param key the key
     * @return the element with key if exists
     */
    public WebElement getElementWithKeyIfExists(String key) {
        WebElement webElement;
        int loopCount = 0;
        while (loopCount < DEFAULT_MAX_ITERATION_COUNT) {
            try {
                webElement = findElementWithKey(key);
                return webElement;
            } catch (WebDriverException e) {
            }
            loopCount++;
            waitByMilliSeconds(DEFAULT_MILLISECOND_WAIT_AMOUNT);
        }
        assertFalse(Boolean.parseBoolean("Element: '" + key + "' doesn't exist."));
        return null;
    }

    /**
     * Switch to.
     */
    public void switchTo() {
        for (String winHandle : webDriver.getWindowHandles()) {
            webDriver.switchTo().window(winHandle);
        }
    }

    /**
     * Click element.
     *
     * @param key the key
     */

    public void sendKeys(String key, String text){
        waitForPageToLoad();
        checkElementVisible2(getBy(key), 30);
        waitElement(key);
        clearAndSendKey(text,key);
        logger.info(text+" written to "+key);
    }

    protected void clearAndSendKey(String text, String key) {
        WebElement webElement = driver.findElement(getBy(key));
        wait.until(ExpectedConditions.presenceOfElementLocated(getBy(key)));
        webElement.clear();
        webElement.sendKeys(text);
    }

    public void clickElement(String key) {
        WebElement element = driver.findElement(getBy(key));
        waitForPageToLoad();
        checkElementVisible2(getBy(key), 30);
        waitElement(key);
        wait.until(ExpectedConditions.elementToBeClickable(element));
        List<WebElement> elements = findElements(key);

        if (elements.size() == 0) {

            logger.info(key + " Element Not Exist or Not Working ");

        }
        if (elements.size() > 0) {

            clickElement(findElement(key));
            logger.info("Clicked to the  " + key + "  element.");;
        }
    }

    public void waitElement(String key) {
        try {
            By byElement = getBy(key);
            wait.until(ExpectedConditions.presenceOfElementLocated(byElement));
        } catch (TimeoutException t) {
            return;
        }
    }

    public By getBy(String key){

        By by = getElementInfoToBy(findElementInfoByKey(key));
        logger.info(key + " elementi " + by.toString() + " by değerine sahip");
        return by;
    }

    public void checkElementVisible2(By by, long timeout) {

        assertTrue(isElementVisible(by, timeout), by.toString() + " elementi görüntülenemedi.");
    }

    public boolean isElementVisible(By by, long timeout){

        try {
            setFluentWait(timeout).until(ExpectedConditions.visibilityOfElementLocated(by));
            logger.info("true");
            return true;
        } catch (Exception e) {
            logger.info("false" + " " + e.getMessage());
            return false;
        }
    }

    public FluentWait<WebDriver> setFluentWait(long timeout){

        FluentWait<WebDriver> fluentWait = new FluentWait<WebDriver>(driver);
        fluentWait.withTimeout(Duration.ofSeconds(timeout))
                .pollingEvery(Duration.ofMillis(pollingEveryValue))
                .ignoring(NoSuchElementException.class);
        return fluentWait;
    }

    public void waitForPageToLoad() {
        ExpectedCondition<Boolean> pageLoadCondition = driver ->
                ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete");

        WebDriverWait wait = new WebDriverWait(driver, 120);
        wait.until(pageLoadCondition);
    }

    /**
     * hoverElement
     *
     * @param element hover
     */
    private void hoverElement(WebElement element) {
        actions.moveToElement(element).build().perform();
    }


    /**
     * clickElement
     *
     * @param element click
     */
    private void clickElement(WebElement element) {
        element.click();
    }

    /**
     * Wait by milli seconds.
     *
     * @param milliseconds the milliseconds
     */
    public void waitByMilliSeconds(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
