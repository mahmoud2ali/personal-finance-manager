
package com.personalfinance.application.financialSummary;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.CategorySummary;
import com.personalfinance.domain.model.FinancialSummary;
import com.personalfinance.domain.repository.FinancialSummaryRepository;

import java.time.LocalDate;
import java.util.List;

public class FinancialSummaryService {

    private final FinancialSummaryRepository financialSummaryRepository;

    public FinancialSummaryService(
            FinancialSummaryRepository financialSummaryRepository
    ) {
        this.financialSummaryRepository = financialSummaryRepository;
    }

    public FinancialSummary getFinancialSummary() {
        return financialSummaryRepository.getFinancialSummary();
    }

    public FinancialSummary getFinancialSummaryBetween(
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);

        return financialSummaryRepository.getFinancialSummaryBetween(
                startDate, endDate
        );
    }

    public List<CategorySummary> getCategorySummaries(
            CategoryType type
    ) {
        return financialSummaryRepository.getCategorySummaries(type);
    }


    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date cannot be null."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }
}
