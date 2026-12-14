package com.argus.application.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.argus.domain.exception.ProductNotFoundException;
import com.argus.domain.model.Product;
import com.argus.domain.port.ProductRepository;

@Service
public class ProductCommandService {

    private final ProductRepository productRepository;
    private final ScraperResolver scraperResolver;

    public ProductCommandService(ProductRepository productRepository, ScraperResolver scraperResolver) {
        this.productRepository = productRepository;
        this.scraperResolver = scraperResolver;
    }

    public Product track(String url, String name, BigDecimal targetPrice) {
        String siteKey = scraperResolver.resolve(url).siteKey();
        return productRepository.save(Product.newTracking(url, name, targetPrice, siteKey));
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product updateTargetPrice(Long id, BigDecimal targetPrice) {
        return productRepository.save(findById(id).withTargetPrice(targetPrice));
    }

    public Product pause(Long id) {
        return productRepository.save(findById(id).paused());
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
