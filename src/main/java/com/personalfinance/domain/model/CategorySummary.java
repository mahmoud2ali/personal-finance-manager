
package com.personalfinance.domain.model;

import java.math.BigDecimal;

public record CategorySummary(
        int categoryId,
        String categoryName,
        BigDecimal totalAmount
) {
}
