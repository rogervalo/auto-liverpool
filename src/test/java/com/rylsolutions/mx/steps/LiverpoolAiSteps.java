package com.rylsolutions.mx.steps;

import ai.alumnium.Alumni;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

public class LiverpoolAiSteps {

    private static final String LIVERPOOL_URL = "https://www.liverpool.com.mx";

    @Autowired
    private ObjectProvider<WebDriver> webDriverProvider;

    @Autowired
    private ObjectProvider<Alumni> alumniProvider;

    @Given("el usuario abre la tienda en línea de Liverpool")
    public void elUsuarioAbreLaTiendaEnLineaDeLiverpool() {
        webDriverProvider.getObject().get(LIVERPOOL_URL);
    }

    @When("el usuario busca el producto {string}")
    public void elUsuarioBuscaElProducto(String producto) {
        alumni().act("busca el producto \"" + producto + "\" en el buscador de la página principal");
    }

    @Then("el usuario debería ver resultados de búsqueda para {string}")
    public void elUsuarioDeberiaVerResultadosDeBusquedaPara(String producto) {
        alumni().check("la página muestra resultados de búsqueda para \"" + producto + "\"");
    }

    @When("el usuario aplica el filtro de marca {string}")
    public void elUsuarioAplicaElFiltroDeMarca(String marca) {
        alumni().act("aplica el filtro de marca \"" + marca + "\" en los resultados de búsqueda");
    }

    @Then("el usuario debería ver productos de la marca {string}")
    public void elUsuarioDeberiaVerProductosDeLaMarca(String marca) {
        alumni().check("los resultados de búsqueda muestran productos de la marca \"" + marca + "\"");
    }

    @When("el usuario abre el primer producto de los resultados")
    public void elUsuarioAbreElPrimerProductoDeLosResultados() {
        alumni().act("abre el primer producto de los resultados de búsqueda");
    }

    @Then("el usuario debería ver el detalle del producto con su botón de compra")
    public void elUsuarioDeberiaVerElDetalleDelProductoConSuBotonDeCompra() {
        alumni().check("la página muestra el detalle del producto y un botón para agregarlo a la bolsa");
    }

    @When("el usuario agrega el primer producto a la bolsa")
    public void elUsuarioAgregaElPrimerProductoALaBolsa() {
        alumni().act("agrega el primer producto a la bolsa de compra");
    }

    @Then("el usuario debería ver una confirmación de que el producto se agregó a la bolsa")
    public void elUsuarioDeberiaVerUnaConfirmacionDeQueElProductoSeAgregoALaBolsa() {
        alumni().check("la página muestra una confirmación de que el producto se agregó a la bolsa");
    }

    @Then("el contador de la bolsa debería mostrar al menos un artículo")
    public void elContadorDeLaBolsaDeberiaMostrarAlMenosUnArticulo() {
        alumni().check("el contador de la bolsa muestra al menos un artículo");
    }

    private Alumni alumni() {
        return alumniProvider.getObject();
    }
}
