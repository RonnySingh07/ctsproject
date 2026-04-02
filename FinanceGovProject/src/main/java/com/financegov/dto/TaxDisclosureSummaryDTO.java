package com.financegov.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxDisclosureSummaryDTO {
    private Long entityId;
    private String entityName;
    private Long totalIncomeDisclosures;
    private Long totalExpenseDisclosures;
    private BigDecimal totalTaxAmount;
    private String complianceStatus; // e.g., "MATCHED" or "POTENTIAL DISCREPANCY"
}