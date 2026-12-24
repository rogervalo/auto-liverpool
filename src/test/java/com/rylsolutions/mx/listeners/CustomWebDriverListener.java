package com.rylsolutions.mx.listeners;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class CustomWebDriverListener implements WebDriverListener {

    private static final Logger log = LoggerFactory.getLogger(CustomWebDriverListener.class);

    @Override
    public void beforeGet(WebDriver driver, String url) {
        log.info("[WebDriver] Navegando a: {}", url);
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        log.info("[WebDriver] Navegación completada: {}", driver.getCurrentUrl());
    }

    @Override
    public void beforeClick(WebElement element) {
        log.info("[WebDriver] Click sobre: {}", describe(element));
    }

    @Override
    public void afterClick(WebElement element) {
        log.info("[WebDriver] Click ejecutado sobre: {}", describe(element));
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        log.info("[WebDriver] sendKeys {} sobre: {}", String.join("", charSequencesToStrings(keysToSend)), describe(element));
    }

    @Override
    public void beforeFindElement(WebDriver driver, By by) {
        log.debug("[WebDriver] Buscando elemento: {}", by);
    }

    @Override
    public void afterFindElement(WebDriver driver, By by, WebElement result) {
        log.debug("[WebDriver] Elemento encontrado: {} -> {}", by, result != null ? "OK" : "null");
    }

    @Override
    public void beforeFindElements(WebDriver driver, By by) {
        log.debug("[WebDriver] Buscando elementos: {}", by);
    }

    @Override
    public void afterFindElements(WebDriver driver, By by, List<WebElement> result) {
        log.debug("[WebDriver] Elementos encontrados: {} -> {} resultado(s)", by, result == null ? 0 : result.size());
    }

    @Override
    public void beforeExecuteScript(WebDriver driver, String script, Object... args) {
        log.info("[WebDriver] Ejecutando script JS: {}", abbreviate(script));
    }

    @Override
    public void afterExecuteScript(WebDriver driver, String script, Object[] args, Object result) {
        log.info("[WebDriver] Script JS finalizado, resultado: {}", result);
    }

    @Override
    public <X> void beforeGetScreenshotAs(WebDriver driver, OutputType<X> target) {
        log.info("[WebDriver] Tomando captura de pantalla...");
    }

    @Override
    public void beforeQuit(WebDriver driver) {
        log.info("[WebDriver] Cerrando navegador...");
    }

    @Override
    public void afterQuit(WebDriver driver) {
        log.info("[WebDriver] Navegador cerrado correctamente");
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException throwable) {
        log.error("[WebDriver] Error en {}.{}(): {}",
                target != null ? target.getClass().getSimpleName() : "unknown",
                method != null ? method.getName() : "unknown",
                throwable != null && throwable.getTargetException() != null
                        ? throwable.getTargetException().getMessage()
                        : throwable,
                throwable);
    }

    private String describe(WebElement element) {
        try {
            return element.getTagName()
                    + (element.getAttribute("id") != null && !element.getAttribute("id").isEmpty()
                    ? "#" + element.getAttribute("id") : "")
                    + (element.getAttribute("data-testid") != null && !element.getAttribute("data-testid").isEmpty()
                    ? "[data-testid=" + element.getAttribute("data-testid") + "]" : "");
        } catch (Exception e) {
            return "<elemento no disponible>";
        }
    }

    private String abbreviate(String script) {
        String singleLine = script.replaceAll("\\s+", " ").trim();
        return singleLine.length() > 80 ? singleLine.substring(0, 80) + "..." : singleLine;
    }

    private static String[] charSequencesToStrings(CharSequence[] items) {
        if (items == null) {
            return new String[0];
        }
        String[] result = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            result[i] = items[i] != null ? items[i].toString() : "";
        }
        return result;
    }
}
