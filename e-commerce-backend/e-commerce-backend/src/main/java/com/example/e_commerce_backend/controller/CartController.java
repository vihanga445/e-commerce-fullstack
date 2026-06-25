package com.example.e_commerce_backend.controller;

import com.example.e_commerce_backend.dto.AddItemToCartRequest;
import com.example.e_commerce_backend.dto.CartDto;
import com.example.e_commerce_backend.dto.CartItemDto;
import com.example.e_commerce_backend.dto.UpdateCartItemRequest;
import com.example.e_commerce_backend.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartDto> createCart() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.createCart());
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartItemDto> addItem(
            @PathVariable String cartId,
            @RequestBody AddItemToCartRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addItem(cartId, request.getProductId()));
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartDto> getCart(@PathVariable String cartId) {
        return ResponseEntity.ok(cartService.getCart(cartId));
    }

    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartItemDto> updateQuantity(
            @PathVariable String cartId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(cartService.updateQuantity(cartId, productId, request.getQuantity()));
    }

    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable String cartId,
            @PathVariable String productId
    ) {
        cartService.removeItem(cartId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{cartId}/items")
    public ResponseEntity<Void> clearCart(@PathVariable String cartId) {
        cartService.clearCart(cartId);
        return ResponseEntity.noContent().build();
    }
}
