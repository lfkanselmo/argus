package com.argus.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank @URL String url,
        String name,
        @DecimalMin(value = "0.01") BigDecimal targetPrice
) {
}
