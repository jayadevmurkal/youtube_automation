package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class Wrappers {
    WebDriver driver;
    WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void navigateToUrl(String url) {
        driver.get(url);
    }

    public void clickElement(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        element.click();
    }

    private void ensureSidebarTabVisible(By tabLocator) {
        List<WebElement> guideButtons = driver.findElements(By.xpath("//ytd-masthead//button[@aria-label='Guide']"));
        if (!guideButtons.isEmpty() && "false".equals(guideButtons.get(0).getAttribute("aria-expanded"))) {
            guideButtons.get(0).click();
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//ytd-guide-renderer//yt-formatted-string[normalize-space()='Explore']")
        ));

        List<WebElement> targets = driver.findElements(tabLocator);
        if (targets.isEmpty() || !targets.get(0).isDisplayed()) {
            List<WebElement> showMoreButtons = driver.findElements(
                    By.xpath("//ytd-guide-renderer//yt-formatted-string[normalize-space()='Show more']/ancestor::a[@id='endpoint']")
            );
            for (WebElement btn : showMoreButtons) {
                if (btn.isDisplayed()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
                    btn.click();
                    targets = driver.findElements(tabLocator);
                    if (!targets.isEmpty() && targets.get(0).isDisplayed()) {
                        break;
                    }
                }
            }
        }
    }

    public void clickSidebarTab(String tabName) {
        By tabLocator = By.xpath(
                "//ytd-guide-entry-renderer//a[@title='" + tabName + "']" +
                " | //ytd-guide-entry-renderer//yt-formatted-string[normalize-space()='" + tabName + "']" +
                " | //a[normalize-space()='" + tabName + "']"
        );
        ensureSidebarTabVisible(tabLocator);
        clickElement(tabLocator);
    }

    public void clickMoviesOrFilmsTab() {
        By filmsTab = By.xpath(
                "//ytd-guide-entry-renderer//a[@title='Movies' or @title='Films' or contains(@href,'/feed/storefront')]" +
                " | //ytd-guide-entry-renderer//yt-formatted-string[normalize-space()='Movies' or normalize-space()='Films']"
        );
        ensureSidebarTabVisible(filmsTab);
        clickElement(filmsTab);
    }

    public void scrollCarouselToExtremeRight(WebElement sectionContainer) {
        By rightArrow = By.xpath(".//div[@id='right-arrow']//button | .//ytd-button-renderer[@id='right-arrow']//button | .//button[@aria-label='Next']");
        while (!sectionContainer.findElements(rightArrow).isEmpty()) {
            WebElement arrow = sectionContainer.findElements(rightArrow).get(0);
            if (!arrow.isDisplayed()) {
                break;
            }
            wait.until(ExpectedConditions.elementToBeClickable(arrow)).click();
        }
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public long parseLikeCount(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String value = text.trim().toUpperCase();
        if (value.endsWith("K")) {
            return (long) (Double.parseDouble(value.replace("K", "")) * 1000);
        }
        if (value.endsWith("M")) {
            return (long) (Double.parseDouble(value.replace("M", "")) * 1000000);
        }
        String digits = value.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }

    public WebElement scrollToSection(By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .pollingEvery(Duration.ofMillis(500))
                .until(d -> {
                    List<WebElement> elements = d.findElements(locator);
                    if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block: 'center'});", elements.get(0));
                        return elements.get(0);
                    }
                    ((JavascriptExecutor) d).executeScript("window.scrollBy(0, 700);");
                    return null;
                });
    }

    public long parseCount(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String value = text.trim().toUpperCase().replace("WATCHING", "").trim();
        if (value.endsWith("K")) {
            return (long) (Double.parseDouble(value.replace("K", "").trim()) * 1000);
        }
        if (value.endsWith("M")) {
            return (long) (Double.parseDouble(value.replace("M", "").trim()) * 1000000);
        }
        String digits = value.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }
}