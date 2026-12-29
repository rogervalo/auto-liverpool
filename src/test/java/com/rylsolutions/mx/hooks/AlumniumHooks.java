package com.rylsolutions.mx.hooks;

import ai.alumnium.Alumni;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

public class AlumniumHooks {

    private static final Logger log = LoggerFactory.getLogger(AlumniumHooks.class);

    @Autowired
    private ObjectProvider<Alumni> alumniProvider;

    private Alumni alumni;

    @Before("@alumnium")
    public void initializeAlumnium(Scenario scenario) {
        alumni = alumniProvider.getObject();
        log.info("Alumnium inicializado para el escenario '{}'", scenario.getName());
    }

    @After("@alumnium")
    public void closeAlumnium(Scenario scenario) {
        if (alumni == null) {
            return;
        }
        try {
            alumni.quit();
            log.info("Alumnium cerrado para el escenario '{}'", scenario.getName());
        } catch (Exception e) {
            log.warn("Error al cerrar Alumnium: {}", e.getMessage());
        } finally {
            alumni = null;
        }
    }
}
