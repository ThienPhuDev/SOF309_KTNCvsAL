package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PackagesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By basePriceInput = By.id("basePrice");
    private final By dailySlotsInput = By.id("dailySlots");
    private final By petTypeInput = By.id("petType");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");

    public PackagesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/packages");
    }

    public boolean isWelcomeDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).isDisplayed();
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillFormAndSave(String code, String name, String basePrice, String dailySlots, String petType) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput)).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(basePriceInput).clear();
        driver.findElement(basePriceInput).sendKeys(basePrice);
        driver.findElement(dailySlotsInput).clear();
        driver.findElement(dailySlotsInput).sendKeys(dailySlots);
        driver.findElement(petTypeInput).clear();
        driver.findElement(petTypeInput).sendKeys(petType);
        driver.findElement(saveButton).click();
    }

    public void clickEditByCode(String code) {
        By rowLocator = By.cssSelector("tr[data-package-code='" + code + "'] button.btn-edit");
        wait.until(ExpectedConditions.elementToBeClickable(rowLocator)).click();
    }

    public void updateNameAndSave(String newName) {
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        nameEl.clear();
        nameEl.sendKeys(newName);
        driver.findElement(saveButton).click();
    }

    public void clickDeleteByCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-package-code='" + code + "'] button.btn-danger");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public void search(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public boolean hasPackageCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-package-code='" + code + "']"));
        return !rows.isEmpty();
    }

    public int getRowCount() {
        return driver.findElements(By.cssSelector("#package-table tbody tr")).size();
    }

    public String getPackageNameByCode(String code) {
        WebElement cell = driver.findElement(By.cssSelector("tr[data-package-code='" + code + "'] td:nth-child(3)"));
        return cell.getText();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }

    public boolean isErrorMessagePresent() {
        return !driver.findElements(errorMsg).isEmpty();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }
}
