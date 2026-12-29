package com.rylsolutions.mx.spring;

import ai.alumnium.Alumni;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.rylsolutions.mx.listeners.CustomWebDriverListener;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ScopedProxyMode;

import java.time.Duration;

@Configuration
@ComponentScan(basePackages = {"com.rylsolutions.mx.pages", "com.rylsolutions.mx.actions"})
public class TestConfig {

    //  mvn test -Dheadless=false -Dcucumber.filter.tags="@alumnium"
    @Bean
    @ScenarioScope(proxyMode = ScopedProxyMode.NO)
    public WebDriver webDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--disable-dev-shm-usage",
                "--no-sandbox",
                "--disable-blink-features=AutomationControlled",
                "--user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        return new EventFiringDecorator<>(new CustomWebDriverListener()).decorate(driver);
    }

    @Bean
    @ScenarioScope(proxyMode = ScopedProxyMode.NO)
    public Alumni alumni(WebDriver driver) {
        return new Alumni(driver);
    }

    @Bean
    public WireMockServer wireMockServer() {
        return new WireMockServer(WireMockConfiguration.options().dynamicPort());
    }
}
