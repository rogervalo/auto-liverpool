package com.rylsolutions.mx.hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UiHooks {

    private static final Logger log = LoggerFactory.getLogger(UiHooks.class);

    private static final Path SCREENSHOTS_DIR = Path.of("target", "screenshots");

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    @Autowired
    private ObjectProvider<WebDriver> webDriverProvider;

    private WebDriver driver;

    @Before(value = "not @api")
    public void initializeWebDriver(Scenario scenario) {
        driver = webDriverProvider.getObject();
        log.info("WebDriver inicializado para el escenario '{}'", scenario.getName());
    }

    @AfterStep(value = "not @api")
    public void captureScreenshotOnFailure(Scenario scenario) {
        if (!scenario.isFailed() || driver == null) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Evidencia_Fallo");
            Files.createDirectories(SCREENSHOTS_DIR);
            Path outputFile = SCREENSHOTS_DIR.resolve(buildFileName(scenario));
            Files.write(outputFile, screenshot);
            log.warn("Captura de fallo guardada en {}", outputFile.toAbsolutePath());
        } catch (Exception e) {
            log.warn("No fue posible capturar la pantalla del escenario '{}': {}", scenario.getName(), e.getMessage());
        }
    }

    @After(value = "not @api and not @alumnium")
    public void closeWebDriver(Scenario scenario) {
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            log.info("WebDriver cerrado para el escenario '{}'", scenario.getName());
        } catch (Exception e) {
            log.warn("Error al cerrar el WebDriver: {}", e.getMessage());
        } finally {
            driver = null;
        }
    }

    private String buildFileName(Scenario scenario) {
        String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        return safeName + "-" + TIMESTAMP.format(LocalDateTime.now()) + ".png";
    }
}
