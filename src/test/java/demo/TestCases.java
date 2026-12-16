package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider {
    ChromeDriver driver;
    Wrappers wrappers;

    @Test
    public void testCase01() {
        System.out.println("------TESTCASE 01 STARTED------");
        wrappers.navigateToUrl("https://www.youtube.com/");
        Assert.assertTrue(driver.getCurrentUrl().contains("youtube.com"), "Not on YouTube URL");

        wrappers.clickSidebarTab("About");

        WebElement aboutContent = wrappers.waitForVisible(
                By.xpath("//section[contains(@class,'ytabout__content')] | //main")
        );
        System.out.println(aboutContent.getText().trim());
        System.out.println("------TESTCASE 01 ENDED------");
    }

    @Test
    public void testCase02() {
        System.out.println("------TESTCASE 02 STARTED------");
        SoftAssert softAssert = new SoftAssert();
        wrappers.navigateToUrl("https://www.youtube.com/");
        wrappers.clickMoviesOrFilmsTab();

        WebElement topSelling = wrappers.waitForVisible(
                By.xpath("//ytd-browse[not(@hidden)]//span[contains(translate(text(),"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'top selling')]"
                        + "/ancestor::*[self::ytd-shelf-renderer or self::ytd-rich-section-renderer][1]")
        );
        wrappers.scrollCarouselToExtremeRight(topSelling);

        List<WebElement> movies = topSelling.findElements(
                By.xpath(".//ytd-grid-movie-renderer | .//ytd-rich-item-renderer")
        );
        WebElement lastMovie = movies.get(movies.size() - 1);

        List<WebElement> badges = lastMovie.findElements(
                By.xpath(".//ytd-badge-supported-renderer//*[not(*)] | .//yt-badge-view-model//*[not(*)]")
        );
        String rating = "";
        for (WebElement badge : badges) {
            String text = badge.getText().trim();
            if (!text.isEmpty() && !text.equalsIgnoreCase("Buy or rent")) {
                rating = text;
            }
        }

        List<String> validRatings = Arrays.asList("A", "U/A", "U", "PG", "PG-13", "R");
        System.out.println("Movie Rating: " + rating);
        softAssert.assertTrue(validRatings.contains(rating), "Unexpected movie rating: " + rating);

        String metadata = lastMovie.findElement(
                By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')]")
        ).getText();
        String category = metadata.replaceAll("[^a-zA-Z0-9 &\\-].*", "").trim();
        System.out.println("Movie Category: " + category);

        List<String> validCategories = Arrays.asList(
                "Comedy", "Animation", "Drama", "Action & adventure", "Indian cinema",
                "Horror", "Romance", "Sci-Fi", "Sci-Fi & fantasy", "Thriller", "Documentary", "Family"
        );
        softAssert.assertTrue(validCategories.contains(category), "Unexpected category: " + category);

        System.out.println("------TESTCASE 02 ENDED------");
        softAssert.assertAll();
    }

    @Test
    public void testCase03() {
        System.out.println("------TESTCASE 03 STARTED------");
        SoftAssert softAssert = new SoftAssert();
        wrappers.navigateToUrl("https://www.youtube.com/");
        wrappers.clickSidebarTab("Music");

        WebElement firstSection = wrappers.waitForVisible(
                By.xpath("(//ytd-browse[not(@hidden)]//ytd-rich-section-renderer[.//yt-lockup-view-model or .//ytd-rich-item-renderer or .//ytd-compact-station-renderer] | //ytd-browse[not(@hidden)]//ytd-shelf-renderer[.//yt-lockup-view-model or .//ytd-compact-station-renderer or .//ytd-grid-playlist-renderer])[1]")
        );
        wrappers.scrollCarouselToExtremeRight(firstSection);

        List<WebElement> playlists = firstSection.findElements(
                By.xpath(".//yt-lockup-view-model | .//ytd-rich-item-renderer[not(.//yt-lockup-view-model)] | .//ytd-compact-station-renderer | .//ytd-grid-playlist-renderer")
        );
        WebElement lastPlaylist = playlists.get(playlists.size() - 1);

        String playlistName = lastPlaylist.findElement(
                By.xpath(".//h3 | .//a[@id='video-title']")
        ).getText().trim();
        System.out.println("Rightmost Playlist: " + playlistName);

        String countText = lastPlaylist.findElement(
                By.xpath(".//yt-thumbnail-overlay-badge-view-model | .//*[@id='video-count-text'] | .//yt-content-metadata-view-model")
        ).getText().replaceAll("[^0-9]", "");
        int trackCount = countText.isEmpty() ? 0 : Integer.parseInt(countText);
        System.out.println("Track Count: " + trackCount);

        softAssert.assertTrue(trackCount <= 50, "Track count is greater than 50: " + trackCount);
        System.out.println("------TESTCASE 03 ENDED------");
        softAssert.assertAll();
    }

   @Test
    public void testCase04() {
        System.out.println("------TESTCASE 04 STARTED------");
        wrappers.navigateToUrl("https://www.youtube.com/");
        wrappers.clickSidebarTab("Live");

        WebElement liveNewsSection = wrappers.scrollToSection(
                By.xpath("//ytd-browse[not(@hidden)]//*[self::span or self::yt-formatted-string][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'live now - news')]/ancestor::*[self::ytd-shelf-renderer or self::ytd-rich-section-renderer][1]")
        );

        List<WebElement> videos = liveNewsSection.findElements(
                By.xpath(".//ytd-grid-video-renderer | .//yt-lockup-view-model | .//ytd-rich-item-renderer[not(.//yt-lockup-view-model) and not(.//ytd-grid-video-renderer)]")
        );
        long totalWatching = 0;

        for (int i = 0; i < 3 && i < videos.size(); i++) {
            WebElement video = videos.get(i);
            String title = video.findElement(
                    By.xpath(".//a[@id='video-title'] | .//h3//a | .//h3")
            ).getText().trim();

            List<WebElement> watchingElements = video.findElements(
                    By.xpath(".//*[self::span or self::div][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'watching') and not(*)]")
            );
            long watchingCount = watchingElements.isEmpty() ? 0 : wrappers.parseCount(watchingElements.get(0).getText());
            totalWatching += watchingCount;

            System.out.println("Title " + (i + 1) + ": " + title);
            System.out.println("Watching: " + watchingCount);
        }

        System.out.println("Total Watching: " + totalWatching);
        System.out.println("------TESTCASE 04 ENDED------");
    }

    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wrappers = new Wrappers(driver);
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}