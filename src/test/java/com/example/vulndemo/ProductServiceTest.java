package com.example.vulndemo;

import com.example.vulndemo.model.Product;
import com.example.vulndemo.service.ProductService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest {

    @Test
    void seededProductsAreLoaded() {
        ProductService service = new ProductService();
        assertEquals(2, service.getAllProducts().size());
    }

    @Test
    void descriptionTemplateIsRendered() {
        ProductService service = new ProductService();
        Product coffee = service.getAllProducts().get(0);
        String rendered = service.renderDescription(coffee);
        assertTrue(rendered.contains("Coffee"));
        assertTrue(rendered.contains("4.5"));
    }

    @Test
    void addingAProductAssignsAnId() {
        ProductService service = new ProductService();
        Product created = service.add("Tea", "Warm ${name}, $${price}", 3.0);
        assertEquals(created, service.getById(created.getId()));
    }

    @Test
    void queryProductEvaluatesExpressionAgainstProduct() {
        ProductService service = new ProductService();
        Product coffee = service.getAllProducts().get(0);
        Object result = service.queryProduct(coffee.getId(), "name");
        assertEquals("Coffee", result);
    }

    @Test
    void generateXmlReportAppliesXsltToProducts() throws Exception {
        ProductService service = new ProductService();
        String identityStylesheet =
                "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">"
                        + "<xsl:template match=\"/\"><xsl:copy-of select=\".\"/></xsl:template>"
                        + "</xsl:stylesheet>";
        String report = service.generateXmlReport(identityStylesheet);
        assertTrue(report.contains("Coffee"));
    }
}
