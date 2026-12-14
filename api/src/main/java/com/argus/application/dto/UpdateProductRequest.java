package com.argus.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;

public record UpdateProductRequest(
        @DecimalMin(value = "0.01") BigDecimal targetPrice, Boolean active) {}
