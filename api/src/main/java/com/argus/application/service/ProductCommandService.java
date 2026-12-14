package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.argus.application.dto.UpdateProductRequest;
import com.argus.domain.exception.ProductNotFoundException;
import com.argus.domain.model.Product;
import com.argus.domain.port.ProductRepository;

@Service
public class ProductCommandService {

    private final ProductRepository productRepository;
    private final ScraperResolver scraperResolver;
    private final Clock clock;

    public ProductCommandService(ProductRepository productRepository, ScraperResolver scraperResolver, Clock clock) {
        this.productRepository = productRepository;
        this.scraperResolver = scraperResolver;
        this.clock = clock;
    }

    public Product track(String url, String name, BigDecimal targetPrice) {
        String siteKey = scraperResolver.resolve(url).siteKey();
        return productRepository.save(Product.newTracking(url, name, targetPrice, siteKey, Instant.now(clock)));
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product update(Long id, UpdateProductRequest changes) {
        Product current = findById(id);
        Product updated = current;
        if (changes.targetPrice() != null) {
            updated = updated.withTargetPrice(changes.targetPrice());
        }
        if (changes.active() != null) {
            updated = changes.active() ? updated.resumed() : updated.paused();
        }
        return updated.equals(current) ? current : productRepository.save(updated);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
