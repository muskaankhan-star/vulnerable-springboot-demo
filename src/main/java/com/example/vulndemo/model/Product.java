package com.example.vulndemo.model;

public class Product {
    private Long id;
    private String name;
    private String descriptionTemplate;
    private double price;

    public Product() {
    }

    public Product(Long id, String name, String descriptionTemplate, double price) {
        this.id = id;
        this.name = name;
        this.descriptionTemplate = descriptionTemplate;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescriptionTemplate() {
        return descriptionTemplate;
    }

    public void setDescriptionTemplate(String descriptionTemplate) {
        this.descriptionTemplate = descriptionTemplate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
