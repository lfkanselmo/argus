package com.argus.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import org.hibernate.validator.constraints.URL;

public record CreateProductRequest(
        @NotBlank @URL String url,
        String name,
        @DecimalMin(value = "0.01") BigDecimal targetPrice) {}
