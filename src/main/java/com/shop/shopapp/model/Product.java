package com.shop.shopapp.model;

public class Product {
    private Long id;
    private String name;
    private Long price;
    private String description;

    public Product(Long id, String name, Long price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Long getPrice() { return price; }
    public String getDescription() { return description; }
}