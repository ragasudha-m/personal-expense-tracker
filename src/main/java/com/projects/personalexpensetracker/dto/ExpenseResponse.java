package com.projects.personalexpensetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
public class ExpenseResponse {

    private Long expenseId;
    private String category;
    private BigDecimal amount;
    private String description;
    private LocalDate createdDate;

}
