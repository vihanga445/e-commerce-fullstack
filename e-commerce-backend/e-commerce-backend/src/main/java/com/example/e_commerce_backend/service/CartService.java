package com.example.e_commerce_backend.service;

import com.example.e_commerce_backend.dto.CartDto;
import com.example.e_commerce_backend.dto.CartItemDto;
import com.example.e_commerce_backend.entity.Cart;
import com.example.e_commerce_backend.entity.CartItem;
import com.example.e_commerce_backend.entity.Product;
import com.example.e_commerce_backend.exception.CartNotFoundException;
import com.example.e_commerce_backend.exception.ProductNotFoundException;
import com.example.e_commerce_backend.repository.CartRepository;
import com.example.e_commerce_backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;



    public CartDto createCart() {
        Cart cart = new Cart();
        cart.setCreatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return toDto(cart);
    }

    public CartItemDto addItem(String cartId, String productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(CartNotFoundException::new);

        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);

        if(product.getStock()<=0){
            throw new RuntimeException("Product is out of stock!");
        }


        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + 1);
            item.setTotalPrice(item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        } else {
            CartItem newItem = new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    1,
                    product.getPrice()
            );
            cart.getItems().add(newItem);
        }

        product.setStock(product.getStock()-1);
        productRepository.save(product);

        updateCartTotal(cart);
        cartRepository.save(cart);

        return existing.map(this::toItemDto)
                .orElseGet(() -> toItemDto(
                        cart.getItems().get(cart.getItems().size() - 1)
                ));
    }

    public CartDto getCart(String cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(CartNotFoundException::new);
        return toDto(cart);
    }

    public CartItemDto updateQuantity(String cartId, String productId, Integer quantity) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(CartNotFoundException::new);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(ProductNotFoundException::new);

        item.setQuantity(quantity);
        item.setTotalPrice(item.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity)));

        updateCartTotal(cart);
        cartRepository.save(cart);

        return toItemDto(item);
    }

    public void removeItem(String cartId, String productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(CartNotFoundException::new);

        boolean removed = cart.getItems()
                .removeIf(i -> i.getProductId().equals(productId));

        if (!removed) throw new ProductNotFoundException();

        updateCartTotal(cart);
        cartRepository.save(cart);
    }

    public void clearCart(String cartId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(CartNotFoundException::new);

        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);

        cartRepository.save(cart);
    }

    private void updateCartTotal(Cart cart) {
        BigDecimal total = cart.getItems().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotalPrice(total);
    }

    private CartDto toDto(Cart cart) {
        List<CartItemDto> items = cart.getItems().stream()
                .map(this::toItemDto)
                .toList();

        return new CartDto(
                cart.getId(),
                cart.getCreatedAt(),
                items,
                cart.getTotalPrice()
        );
    }

    private CartItemDto toItemDto(CartItem item) {
        return new CartItemDto(
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getTotalPrice()
        );
    }

}
