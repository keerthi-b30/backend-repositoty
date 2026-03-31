package com.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Min(0)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Min(0)
    @Column(nullable = false)
    private Integer stockQuantity = 0;

    @Column
    private String imageUrl;

    @Column
    private String category;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Product() {}

    public Product(Long id, String name, String description, BigDecimal price,
                   Integer stockQuantity, String imageUrl, String category,
                   boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
        this.category = category;
        this.active = active;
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

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId()                  { return id; }
    public String getName()              { return name; }
    public String getDescription()       { return description; }
    public BigDecimal getPrice()         { return price; }
    public Integer getStockQuantity()    { return stockQuantity; }
    public String getImageUrl()          { return imageUrl; }
    public String getCategory()          { return category; }
    public boolean isActive()            { return active; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id)                           { this.id = id; }
    public void setName(String name)                     { this.name = name; }
    public void setDescription(String description)       { this.description = description; }
    public void setPrice(BigDecimal price)               { this.price = price; }
    public void setStockQuantity(Integer stockQuantity)  { this.stockQuantity = stockQuantity; }
    public void setImageUrl(String imageUrl)             { this.imageUrl = imageUrl; }
    public void setCategory(String category)             { this.category = category; }
    public void setActive(boolean active)                { this.active = active; }
    public void setCreatedAt(LocalDateTime createdAt)    { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)    { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stockQuantity = 0;
        private String imageUrl;
        private String category;
        private boolean active = true;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id)                           { this.id = id; return this; }
        public Builder name(String name)                     { this.name = name; return this; }
        public Builder description(String description)       { this.description = description; return this; }
        public Builder price(BigDecimal price)               { this.price = price; return this; }
        public Builder stockQuantity(Integer stockQuantity)  { this.stockQuantity = stockQuantity; return this; }
        public Builder imageUrl(String imageUrl)             { this.imageUrl = imageUrl; return this; }
        public Builder category(String category)             { this.category = category; return this; }
        public Builder active(boolean active)                { this.active = active; return this; }

        public Product build() {
            return new Product(id, name, description, price, stockQuantity,
                               imageUrl, category, active, createdAt, updatedAt);
        }
    }
}