package com.projects.personalexpensetracker.controller;

import com.projects.personalexpensetracker.dto.ExpenseRequest;
import com.projects.personalexpensetracker.dto.ExpenseResponse;
import com.projects.personalexpensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpensesForUser() {
        List<ExpenseResponse> expenses = expenseService.getExpenses();
        return ResponseEntity.ok(expenses);
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> addExpense(@Valid @RequestBody ExpenseRequest expense) {

        ExpenseResponse result = expenseService.addExpense(expense);

        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getExpenseById(@PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.getExpenseById(expenseId));
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> deleteExpense(@PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.deleteExpense(expenseId));
    }

    @GetMapping("/category")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByCategory(@RequestParam String category) {
        List<ExpenseResponse> expenses = expenseService.getExpenseByCategory(category);
        if(expenses.isEmpty()) 
            return ResponseEntity.ok().build();
        return ResponseEntity.ok(expenses);
    
    }

    @GetMapping("/date")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByDate(@RequestParam LocalDate fromDate, @RequestParam LocalDate toDate) {
        List<ExpenseResponse> expenses = expenseService.getExpenseByDate(fromDate, toDate);
        if(expenses.isEmpty()) 
            return ResponseEntity.ok().build();
        return ResponseEntity.ok(expenses);
    }


}
