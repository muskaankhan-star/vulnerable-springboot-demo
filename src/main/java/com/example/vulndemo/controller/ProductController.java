package com.example.vulndemo.controller;

import com.example.vulndemo.model.Product;
import com.example.vulndemo.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return productService.getById(id);
    }

    @GetMapping("/{id}/description")
    public String getProductDescription(@PathVariable Long id) {
        Product product = productService.getById(id);
        return product != null ? productService.renderDescription(product) : "Product not found";
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.add(product.getName(), product.getDescriptionTemplate(), product.getPrice());
    }

    @PostMapping("/config")
    public Map<String, Object> loadConfig(@RequestBody String yamlBody) {
        return productService.loadSupplementalConfig(yamlBody);
    }
}
