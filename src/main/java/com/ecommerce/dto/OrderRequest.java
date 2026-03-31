package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public class OrderRequest {

    @NotBlank(message = "Shipping address is required")
    private String shippingAddress;

    private String paymentReference;

    public OrderRequest() {}

    public OrderRequest(String shippingAddress, String paymentReference) {
        this.shippingAddress = shippingAddress;
        this.paymentReference = paymentReference;
    }

    public String getShippingAddress()  { return shippingAddress; }
    public String getPaymentReference() { return paymentReference; }

    public void setShippingAddress(String shippingAddress)   { this.shippingAddress = shippingAddress; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
}