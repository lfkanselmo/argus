package com.argus.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

public record CreateProductRequest(
        @NotBlank @URL @Size(max = 2048) String url,
        @Size(max = 255) String name,
        @DecimalMin(value = "0.01") BigDecimal targetPrice) {}
