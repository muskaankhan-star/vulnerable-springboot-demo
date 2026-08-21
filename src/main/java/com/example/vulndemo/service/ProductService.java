package com.example.vulndemo.service;

import com.example.vulndemo.model.Product;
import com.example.vulndemo.util.DescriptionTemplateUtil;
import com.example.vulndemo.util.LegacyAuditLogger;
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
}
