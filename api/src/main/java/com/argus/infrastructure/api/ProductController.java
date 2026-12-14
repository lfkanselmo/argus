package com.argus.infrastructure.api;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.argus.application.dto.CreateProductRequest;
import com.argus.application.dto.PriceHistoryPointResponse;
import com.argus.application.dto.ProductResponse;
import com.argus.application.dto.UpdateProductRequest;
import com.argus.application.service.ProductCommandService;
import com.argus.domain.model.Product;
import com.argus.domain.port.PriceRecordRepository;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {

    private final ProductCommandService productCommandService;
    private final PriceRecordRepository priceRecordRepository;
    private final Clock clock;

    ProductController(
            ProductCommandService productCommandService, PriceRecordRepository priceRecordRepository, Clock clock) {
        this.productCommandService = productCommandService;
        this.priceRecordRepository = priceRecordRepository;
        this.clock = clock;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductResponse create(@Valid @RequestBody CreateProductRequest request) {
        Product product = productCommandService.track(request.url(), request.name(), request.targetPrice());
        return toResponse(product);
    }

    @GetMapping
    List<ProductResponse> findAll() {
        return productCommandService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    ProductResponse findById(@PathVariable Long id) {
        return toResponse(productCommandService.findById(id));
    }

    @GetMapping("/{id}/history")
    List<PriceHistoryPointResponse> history(
            @PathVariable Long id,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        productCommandService.findById(id);
        Instant effectiveFrom = from != null ? from : Instant.EPOCH;
        Instant effectiveTo = to != null ? to : Instant.now(clock);
        return priceRecordRepository.findHistoryByProductId(id, effectiveFrom, effectiveTo).stream()
                .map(PriceHistoryPointResponse::of)
                .toList();
    }

    @PatchMapping("/{id}")
    ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        Product product = productCommandService.findById(id);
        if (request.targetPrice() != null) {
            product = productCommandService.updateTargetPrice(id, request.targetPrice());
        }
        if (Boolean.FALSE.equals(request.active())) {
            product = productCommandService.pause(id);
        }
        if (Boolean.TRUE.equals(request.active())) {
            product = productCommandService.resume(id);
        }
        return toResponse(product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        productCommandService.delete(id);
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.of(
                product,
                priceRecordRepository.findLatestValidByProductId(product.id()).orElse(null));
    }
}
