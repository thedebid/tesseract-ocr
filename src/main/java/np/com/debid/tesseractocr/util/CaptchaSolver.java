package np.com.debid.tesseractocr.util;

import io.github.bonigarcia.wdm.WebDriverManager;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CaptchaSolver {

    private static final Logger logger = LoggerFactory.getLogger(CaptchaSolver.class);

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final String IPO_RESULT_URL = "https://iporesult.cdsc.com.np/";

    public static String solveCaptcha() {
//      WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        options.addArguments(
                "user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/87.0.4280.88 Safari/537.36");

        WebDriver webDriver = new ChromeDriver(options);
        FluentWait<WebDriver> driverFluentWait = new FluentWait<>(webDriver)
                .withTimeout(Duration.ofMinutes(5))
                .pollingEvery(Duration.ofSeconds(20))
                .ignoring(ElementNotInteractableException.class);

        logger.info("Starting extraction at {}", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        // Navigate to the IPO result page
        webDriver.navigate().to(IPO_RESULT_URL);

        // Wait for the captcha image to be visible
        logger.info("Waiting for captcha to be visible...");
        WebElement captchaElement = driverFluentWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("img[alt='captcha']")));

        // Capture the captcha image
        logger.info("Captcha is visible.");
        File captchaImage = captchaElement.getScreenshotAs(OutputType.FILE);

        // Solve the captcha using Tesseract OCR
        logger.info("Solving captcha...");
        logger.info("loading tesseract...");
        ITesseract tesseract = new Tesseract();

        // Set tesseract installation path if needed
        tesseract.setDatapath("/opt/homebrew/Cellar/tesseract/5.5.1/share/tessdata");
        tesseract.setLanguage("eng");
        tesseract.setTessVariable("tessedit_char_whitelist", "0123456789");
        tesseract.setPageSegMode(7);

        try {
            // Read the image file
            BufferedImage image = ImageIO.read(new File(captchaImage.toURI()));

            // Perform OCR on the image
            return tesseract.doOCR(image);
        } catch (TesseractException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}