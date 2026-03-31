package com.ecommerce.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.Cart.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for user id: " + userId));
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    @Transactional
    public Cart addItemToCart(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Cart cart = getCartByUserId(userId);
        Product product = productService.getProductById(productId);

        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException(
                    "Not enough stock for: " + product.getName()
                    + ". Available: " + product.getStockQuantity());
        }

        // Find existing item in cart for this product
        CartItem existingItem = null;
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {
            int newQty = existingItem.getQuantity() + quantity;
            if (product.getStockQuantity() < newQty) {
                throw new IllegalStateException(
                        "Not enough stock. Available: " + product.getStockQuantity());
            }
            existingItem.setQuantity(newQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();
            cart.getItems().add(newItem);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart updateItemQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getCartByUserId(userId);

        if (quantity <= 0) {
            return removeItemFromCart(userId, productId);
        }

        Product product = productService.getProductById(productId);
        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException(
                    "Not enough stock for: " + product.getName()
                    + ". Available: " + product.getStockQuantity());
        }

        CartItem target = null;
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                target = item;
                break;
            }
        }
        if (target == null) {
            throw new ResourceNotFoundException("Product not found in cart");
        }

        target.setQuantity(quantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItemFromCart(Long userId, Long productId) {
        Cart cart = getCartByUserId(userId);
        boolean removed = cart.getItems().removeIf(
                item -> item.getProduct().getId().equals(productId));
        if (!removed) {
            throw new ResourceNotFoundException("Product not found in cart");
        }
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cart.getItems().clear();
        return cartRepository.save(cart);
    }
}