package com.ecommerce.controller;

import com.ecommerce.model.Cart;
import com.ecommerce.service.CartService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<Cart> getCart(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.getCartByUserId(userId(userDetails)));
    }

    @PostMapping("/items")
    public ResponseEntity<Cart> addItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Integer> body) {

        Long productId = Long.valueOf(body.get("productId"));
        int quantity   = body.getOrDefault("quantity", 1);
        return ResponseEntity.ok(
                cartService.addItemToCart(userId(userDetails), productId, quantity));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<Cart> updateItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> body) {

        int quantity = body.get("quantity");
        return ResponseEntity.ok(
                cartService.updateItemQuantity(userId(userDetails), productId, quantity));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Cart> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                cartService.removeItemFromCart(userId(userDetails), productId));
    }

    @DeleteMapping
    public ResponseEntity<Cart> clearCart(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.clearCart(userId(userDetails)));
    }

    private Long userId(@NotNull UserDetails userDetails) {
        return Long.parseLong(userDetails.getUsername());
    }
}