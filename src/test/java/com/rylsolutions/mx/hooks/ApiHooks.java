package com.rylsolutions.mx.hooks;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.jayway.jsonpath.JsonPath;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.RestAssured;
import net.minidev.json.JSONValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

public class ApiHooks {

    private static final Logger log = LoggerFactory.getLogger(ApiHooks.class);

    private static final String CATALOG_FILE = "mock-liverpool-catalog.json";

    @Autowired
    private WireMockServer wireMockServer;

    @Before("@api")
    public void startMockServer() throws IOException {
        if (!wireMockServer.isRunning()) {
            wireMockServer.start();
        }
        wireMockServer.resetAll();
        String catalogJson = Files.readString(resolveCatalogPath());
        configureStubs(catalogJson);
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = wireMockServer.port();
        log.info("WireMock disponible en http://localhost:{} con catálogo {}", wireMockServer.port(), CATALOG_FILE);
    }

    @After("@api")
    public void stopMockServer() {
        if (wireMockServer.isRunning()) {
            wireMockServer.stop();
            log.info("WireMock detenido");
        }
    }

    private Path resolveCatalogPath() {
        Path candidate = Path.of(CATALOG_FILE);
        if (Files.exists(candidate)) {
            return candidate;
        }
        Path inWorkingDirectory = Path.of(System.getProperty("user.dir"), CATALOG_FILE);
        if (Files.exists(inWorkingDirectory)) {
            return inWorkingDirectory;
        }
        throw new IllegalStateException("No se encontró el archivo " + CATALOG_FILE
                + " en la raíz del proyecto (buscado en " + candidate.toAbsolutePath()
                + " y " + inWorkingDirectory.toAbsolutePath() + ")");
    }

    private void configureStubs(String catalogJson) {
        List<Map<String, Object>> productos = JsonPath.parse(catalogJson).read("$.catalogo.productos");

        wireMockServer.stubFor(get(urlEqualTo("/api/v1/productos"))
                .willReturn(ok(catalogJson)
                        .withHeader("Content-Type", "application/json")));

        for (Map<String, Object> producto : productos) {
            Object id = producto.get("id");
            wireMockServer.stubFor(get(urlEqualTo("/api/v1/productos/" + id))
                    .atPriority(1)
                    .willReturn(ok(JSONValue.toJSONString(producto))
                            .withHeader("Content-Type", "application/json")));
        }

        wireMockServer.stubFor(get(urlPathMatching("/api/v1/productos/[^/]+"))
                .atPriority(5)
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"PRODUCTO_NO_ENCONTRADO\",\"mensaje\":\"No existe un producto con el identificador solicitado\"}")));

        wireMockServer.stubFor(post(urlEqualTo("/api/v1/carrito"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Location", "/api/v1/carrito/7001")
                        .withBody("{\"id\":7001,\"productoId\":1001,\"cantidad\":2,"
                                + "\"precioUnitario\":18999.0,\"subtotal\":37998.0,\"status\":\"CREADO\"}")));

        wireMockServer.stubFor(put(urlPathMatching("/api/v1/productos/\\d+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1001,\"sku\":\"LIV-CEL-1001\",\"nombre\":\"iPhone 15 Pro\","
                                + "\"marca\":\"Apple\",\"categoria\":\"Celulares y Smartphones\","
                                + "\"precioOriginal\":24999.0,\"precioDescuento\":17999.0,"
                                + "\"disponible\":true,\"stock\":18,\"actualizado\":true}")));

        wireMockServer.stubFor(patch(urlPathMatching("/api/v1/productos/\\d+/stock"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1001,\"stock\":42,\"disponible\":true,"
                                + "\"actualizadoParcialmente\":true}")));

        wireMockServer.stubFor(delete(urlPathMatching("/api/v1/carrito/\\d+"))
                .willReturn(aResponse().withStatus(204)));
    }
}
