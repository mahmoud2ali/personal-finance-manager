package com.personalfinance.domain.repository;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.CategorySummary;
import com.personalfinance.domain.model.FinancialSummary;

import java.time.LocalDate;
import java.util.List;

public interface FinancialSummaryRepository {
    FinancialSummary getFinancialSummary();

    FinancialSummary getFinancialSummaryBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<CategorySummary> getCategorySummaries(
            CategoryType type
    );

}
