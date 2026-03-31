package com.ecommerce.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(columnDefinition = "TEXT")
    private String shippingAddress;

    @Column
    private String paymentReference;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Order() {}

    public Order(Long id, User user, List<OrderItem> items, OrderStatus status,
                 BigDecimal totalAmount, String shippingAddress, String paymentReference,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.items = items != null ? items : new ArrayList<>();
        this.status = status != null ? status : OrderStatus.PENDING;
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.paymentReference = paymentReference;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum OrderStatus {
        PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, REFUNDED
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId()                    { return id; }
    public User getUser()                  { return user; }
    public List<OrderItem> getItems()      { return items; }
    public OrderStatus getStatus()         { return status; }
    public BigDecimal getTotalAmount()     { return totalAmount; }
    public String getShippingAddress()     { return shippingAddress; }
    public String getPaymentReference()    { return paymentReference; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
    public LocalDateTime getUpdatedAt()    { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id)                             { this.id = id; }
    public void setUser(User user)                         { this.user = user; }
    public void setItems(List<OrderItem> items)            { this.items = items; }
    public void setStatus(OrderStatus status)              { this.status = status; }
    public void setTotalAmount(BigDecimal totalAmount)     { this.totalAmount = totalAmount; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public void setPaymentReference(String ref)            { this.paymentReference = ref; }
    public void setCreatedAt(LocalDateTime createdAt)      { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)      { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private User user;
        private List<OrderItem> items = new ArrayList<>();
        private OrderStatus status = OrderStatus.PENDING;
        private BigDecimal totalAmount;
        private String shippingAddress;
        private String paymentReference;

        public Builder id(Long id)                             { this.id = id; return this; }
        public Builder user(User user)                         { this.user = user; return this; }
        public Builder items(List<OrderItem> items)            { this.items = items; return this; }
        public Builder status(OrderStatus status)              { this.status = status; return this; }
        public Builder totalAmount(BigDecimal totalAmount)     { this.totalAmount = totalAmount; return this; }
        public Builder shippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; return this; }
        public Builder paymentReference(String ref)            { this.paymentReference = ref; return this; }

        public Order build() {
            return new Order(id, user, items, status, totalAmount,
                             shippingAddress, paymentReference, null, null);
        }
    }

    // =========================================================================
    // OrderItem (nested entity)
    // =========================================================================

    @Entity
    @Table(name = "order_items")
    public static class OrderItem {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "order_id", nullable = false)
        private Order order;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "product_id", nullable = false)
        private Product product;

        @Column(nullable = false)
        private Integer quantity;

        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal unitPrice;

        public OrderItem() {}

        public OrderItem(Long id, Order order, Product product,
                         Integer quantity, BigDecimal unitPrice) {
            this.id = id;
            this.order = order;
            this.product = product;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public BigDecimal getSubtotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }

        // ── Getters ───────────────────────────────────────────────────────────

        public Long getId()              { return id; }
        public Order getOrder()          { return order; }
        public Product getProduct()      { return product; }
        public Integer getQuantity()     { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }

        // ── Setters ───────────────────────────────────────────────────────────

        public void setId(Long id)                   { this.id = id; }
        public void setOrder(Order order)            { this.order = order; }
        public void setProduct(Product product)      { this.product = product; }
        public void setQuantity(Integer quantity)    { this.quantity = quantity; }
        public void setUnitPrice(BigDecimal price)   { this.unitPrice = price; }

        // ── Builder ───────────────────────────────────────────────────────────

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id;
            private Order order;
            private Product product;
            private Integer quantity;
            private BigDecimal unitPrice;

            public Builder id(Long id)                 { this.id = id; return this; }
            public Builder order(Order order)          { this.order = order; return this; }
            public Builder product(Product product)    { this.product = product; return this; }
            public Builder quantity(Integer quantity)  { this.quantity = quantity; return this; }
            public Builder unitPrice(BigDecimal price) { this.unitPrice = price; return this; }

            public OrderItem build() {
                return new OrderItem(id, order, product, quantity, unitPrice);
            }
        }
    }
}