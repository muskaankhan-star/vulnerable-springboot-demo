package com.example.vulndemo.service;

import com.example.vulndemo.model.Product;
import com.example.vulndemo.util.DescriptionTemplateUtil;
import com.example.vulndemo.util.LegacyAuditLogger;
import com.example.vulndemo.util.ProductQueryUtil;
import com.example.vulndemo.util.XsltReportUtil;
import com.example.vulndemo.util.YamlConfigLoader;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    private final DescriptionTemplateUtil templateUtil = new DescriptionTemplateUtil();
    private final LegacyAuditLogger auditLogger = new LegacyAuditLogger();
    private final YamlConfigLoader yamlConfigLoader = new YamlConfigLoader();
    private final ProductQueryUtil queryUtil = new ProductQueryUtil();
    private final XsltReportUtil xsltReportUtil = new XsltReportUtil();

    public ProductService() {
        seedSampleProducts();
    }

    private void seedSampleProducts() {
        add("Coffee", "Fresh ${name}, only $${price}!", 4.50);
        add("Notebook", "A simple ${name} for $${price}.", 2.25);
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product getById(Long id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Product add(String name, String descriptionTemplate, double price) {
        Product product = new Product(idSequence.incrementAndGet(), name, descriptionTemplate, price);
        products.add(product);
        auditLogger.logProductCreated(product.getId(), product.getName());
        return product;
    }

    public String renderDescription(Product product) {
        auditLogger.logProductAccess(product.getId());
        Map<String, String> values = new HashMap<>();
        values.put("name", product.getName());
        values.put("price", String.valueOf(product.getPrice()));
        return templateUtil.renderDescription(product.getDescriptionTemplate(), values);
    }

    public Map<String, Object> loadSupplementalConfig(String yamlContent) {
        return yamlConfigLoader.loadConfig(yamlContent);
    }

    public Object queryProduct(Long id, String expression) {
        Product product = getById(id);
        return product != null ? queryUtil.evaluate(product, expression) : null;
    }

    public String generateXmlReport(String xslt) throws Exception {
        StringBuilder xml = new StringBuilder("<products>");
        for (Product product : products) {
            xml.append("<product>")
                    .append("<id>").append(product.getId()).append("</id>")
                    .append("<name>").append(product.getName()).append("</name>")
                    .append("<price>").append(product.getPrice()).append("</price>")
                    .append("</product>");
        }
        xml.append("</products>");
        return xsltReportUtil.transform(xml.toString(), xslt);
    }
}
