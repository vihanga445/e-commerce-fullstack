package com.example.e_commerce_backend.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(){
        super("Product Not Found");
    }
}
