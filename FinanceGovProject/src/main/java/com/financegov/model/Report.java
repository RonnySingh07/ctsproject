package com.financegov.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;
    
    @NotBlank(message = "Scope is mandatory (PROGRAM, TAX, etc.)")
    private String scope; 

    @NotBlank(message = "Module name cannot be empty")
    private String moduleName;

    @Min(value = 0, message = "Applications cannot be negative")
    private Integer totalApplied;

    private Integer approved;
    private Integer rejected;
    
    @DecimalMin(value = "0.0", message = "Budget must be positive")
    private Double totalBudget;

    @DecimalMin(value = "0.0", message = "Budget used must be positive")
    private Double budgetUsed;

    private Double remainingBudget;
    
    private LocalDateTime generatedDate;
}


























/*package com.FinanceGovProject.New.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // This is the fix!
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;
    private String scope; 
    private String moduleName;
    private Integer totalApplied;
    private Integer approved;
    private Integer rejected;
    
    // These will be NULL for Tax/Subsidy/Compliance
    private Double totalBudget;
    private Double budgetUsed;
    
    private LocalDateTime generatedDate;
    }
*/