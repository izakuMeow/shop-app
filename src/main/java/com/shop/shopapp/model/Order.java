package com.shop.shopapp.model;

public class Order {
    private Long id;
    private Long productId;
    private String status;
    private String paymentId;
    private String paymentUrl;

    public Order(Long id, Long productId, String status, String paymentId, String paymentUrl) {
        this.id = id;
        this.productId = productId;
        this.status = status;
        this.paymentId = paymentId;
        this.paymentUrl = paymentUrl;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getStatus() { return status; }
    public String getPaymentId() { return paymentId; }
    public String getPaymentUrl() { return paymentUrl; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }
}