package com.argus.application.dto;

import java.math.BigDecimal;

public record UpdateProductRequest(BigDecimal targetPrice, Boolean active) {
}
