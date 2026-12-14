package com.argus.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.argus.domain.model.Product;
import com.argus.domain.port.ProductRepository;

@Repository
class JpaProductRepository implements ProductRepository {

    private final SpringDataProductRepository springDataProductRepository;

    JpaProductRepository(SpringDataProductRepository springDataProductRepository) {
        this.springDataProductRepository = springDataProductRepository;
    }

    @Override
    public Product save(Product product) {
        return springDataProductRepository
                .save(ProductEntity.fromDomain(product))
                .toDomain();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return springDataProductRepository.findById(id).map(ProductEntity::toDomain);
    }

    @Override
    public List<Product> findAllActive() {
        return springDataProductRepository.findByActiveTrue().stream()
                .map(ProductEntity::toDomain)
                .toList();
    }

    @Override
    public List<Product> findAll() {
        return springDataProductRepository.findAll().stream()
                .map(ProductEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        springDataProductRepository.deleteById(id);
    }
}
