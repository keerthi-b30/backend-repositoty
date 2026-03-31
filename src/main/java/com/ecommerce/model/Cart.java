package com.ecommerce.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Cart() {}

    public Cart(Long id, User user, List<CartItem> items,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.items = items != null ? items : new ArrayList<>();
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

    public BigDecimal getTotalPrice() {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId()                  { return id; }
    public User getUser()                { return user; }
    public List<CartItem> getItems()     { return items; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id)                         { this.id = id; }
    public void setUser(User user)                     { this.user = user; }
    public void setItems(List<CartItem> items)         { this.items = items; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)  { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private User user;
        private List<CartItem> items = new ArrayList<>();
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id)                   { this.id = id; return this; }
        public Builder user(User user)               { this.user = user; return this; }
        public Builder items(List<CartItem> items)   { this.items = items; return this; }

        public Cart build() {
            return new Cart(id, user, items, createdAt, updatedAt);
        }
    }

    // =========================================================================
    // CartItem (nested entity)
    // =========================================================================

    @Entity
    @Table(name = "cart_items")
    public static class CartItem {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "cart_id", nullable = false)
        private Cart cart;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "product_id", nullable = false)
        private Product product;

        @Column(nullable = false)
        private Integer quantity;

        public CartItem() {}

        public CartItem(Long id, Cart cart, Product product, Integer quantity) {
            this.id = id;
            this.cart = cart;
            this.product = product;
            this.quantity = quantity;
        }

        public BigDecimal getSubtotal() {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity));
        }

        // ── Getters ───────────────────────────────────────────────────────────

        public Long getId()        { return id; }
        public Cart getCart()      { return cart; }
        public Product getProduct(){ return product; }
        public Integer getQuantity(){ return quantity; }

        // ── Setters ───────────────────────────────────────────────────────────

        public void setId(Long id)             { this.id = id; }
        public void setCart(Cart cart)         { this.cart = cart; }
        public void setProduct(Product product){ this.product = product; }
        public void setQuantity(Integer quantity){ this.quantity = quantity; }

        // ── Builder ───────────────────────────────────────────────────────────

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id;
            private Cart cart;
            private Product product;
            private Integer quantity;

            public Builder id(Long id)             { this.id = id; return this; }
            public Builder cart(Cart cart)         { this.cart = cart; return this; }
            public Builder product(Product product){ this.product = product; return this; }
            public Builder quantity(Integer quantity){ this.quantity = quantity; return this; }

            public CartItem build() {
                return new CartItem(id, cart, product, quantity);
            }
        }
    }
}