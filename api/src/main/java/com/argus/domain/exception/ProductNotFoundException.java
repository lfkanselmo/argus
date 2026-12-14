package com.argus.domain.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long productId) {
        super("No existe un producto trackeado con id " + productId);
    }
}
