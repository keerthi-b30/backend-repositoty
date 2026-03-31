package com.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String username;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cart cart;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders;

    public User() {}

    public User(Long id, String username, String email, String password,
                Role role, LocalDateTime createdAt, Cart cart, List<Order> orders) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
        this.cart = cart;
        this.orders = orders;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public enum Role { USER, ADMIN }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId()                  { return id; }
    public String getUsername()          { return username; }
    public String getEmail()             { return email; }
    public String getPassword()          { return password; }
    public Role getRole()                { return role; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public Cart getCart()                { return cart; }
    public List<Order> getOrders()       { return orders; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id)                         { this.id = id; }
    public void setUsername(String username)           { this.username = username; }
    public void setEmail(String email)                 { this.email = email; }
    public void setPassword(String password)           { this.password = password; }
    public void setRole(Role role)                     { this.role = role; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }
    public void setCart(Cart cart)                     { this.cart = cart; }
    public void setOrders(List<Order> orders)          { this.orders = orders; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String username;
        private String email;
        private String password;
        private Role role = Role.USER;
        private LocalDateTime createdAt;
        private Cart cart;
        private List<Order> orders;

        public Builder id(Long id)                         { this.id = id; return this; }
        public Builder username(String username)           { this.username = username; return this; }
        public Builder email(String email)                 { this.email = email; return this; }
        public Builder password(String password)           { this.password = password; return this; }
        public Builder role(Role role)                     { this.role = role; return this; }
        public Builder createdAt(LocalDateTime createdAt)  { this.createdAt = createdAt; return this; }
        public Builder cart(Cart cart)                     { this.cart = cart; return this; }
        public Builder orders(List<Order> orders)          { this.orders = orders; return this; }

        public User build() {
            return new User(id, username, email, password, role, createdAt, cart, orders);
        }
    }
}