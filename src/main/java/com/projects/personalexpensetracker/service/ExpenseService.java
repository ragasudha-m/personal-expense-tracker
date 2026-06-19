package com.projects.personalexpensetracker.service;

import com.projects.personalexpensetracker.dto.ExpenseRequest;
import com.projects.personalexpensetracker.dto.ExpenseResponse;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {
    ExpenseResponse addExpense(ExpenseRequest expense);
    ExpenseResponse getExpenseById(Long expenseId);
    List<ExpenseResponse> getExpenses();
    ExpenseResponse deleteExpense(Long expenseId);
    List<ExpenseResponse> getExpenseByCategory(String category);
    List<ExpenseResponse> getExpenseByDate(LocalDate fromDate, LocalDate toDate);

}
