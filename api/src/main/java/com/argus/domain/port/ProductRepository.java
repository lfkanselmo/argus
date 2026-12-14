package com.argus.domain.port;

import java.util.List;
import java.util.Optional;

import com.argus.domain.model.Product;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(Long id);

    List<Product> findAllActive();

    List<Product> findAll();

    void deleteById(Long id);
}
