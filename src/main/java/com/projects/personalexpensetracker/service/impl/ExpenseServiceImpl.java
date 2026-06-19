package com.projects.personalexpensetracker.service.impl;

import com.projects.personalexpensetracker.dto.ExpenseRequest;
import com.projects.personalexpensetracker.dto.ExpenseResponse;
import com.projects.personalexpensetracker.entity.Expense;
import com.projects.personalexpensetracker.entity.User;
import com.projects.personalexpensetracker.exception.ResourceNotFoundException;
import com.projects.personalexpensetracker.repository.ExpenseRepository;
import com.projects.personalexpensetracker.repository.UserRepository;
import com.projects.personalexpensetracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;

    private final UserRepository userRepository;

    @Override
    public ExpenseResponse addExpense(ExpenseRequest expense) {
        Expense expenseRes = expenseRepository.save(mapToExpenseEntity(expense));
        log.info("Expense added : {}", expenseRes);
        return mapToExpenseResponse(expenseRes);
    }

    @Transactional(readOnly = true)
    @Override
    public ExpenseResponse getExpenseById(Long expenseId) {
       Expense exp =  expenseRepository.findByUserAndExpenseId(getUser(), expenseId).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
       log.info("Expense details fetched for ID: {}", expenseId);
       return mapToExpenseResponse(exp);
    }

    @Transactional(readOnly = true)
    // TODO: user.getExpenses instead of findByUser 
    @Override
    public List<ExpenseResponse> getExpenses() {
        User user = getUser();
        List<Expense> expense = expenseRepository.findByUser(user);
        log.info("Expenses details are fetched for user : {}", user.getEmail());
        return expense.stream().map(this::mapToExpenseResponse).toList();
    }

    @Override
    public ExpenseResponse deleteExpense(Long expenseId) {
        User user = getUser();
        Expense expense = expenseRepository.findByUserAndExpenseId(user, expenseId).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        expenseRepository.delete(expense);
        log.info("Expense deleted : {}", expenseId);
        return mapToExpenseResponse(expense);
    }


    @Transactional(readOnly = true)
    @Override
    public List<ExpenseResponse> getExpenseByCategory(String category) {
         User user = getUser();
         List<Expense> expenses = expenseRepository.findByUserAndCategory(user, category);
         log.info("Expense details are fetched for user: {}, category: {}", user.getEmail(), category);
         return expenses.stream().map(this::mapToExpenseResponse).toList();

    }

    @Transactional(readOnly = true)
    @Override
    public List<ExpenseResponse> getExpenseByDate(LocalDate from, LocalDate to) {
        if (from.isAfter(to))
            throw new IllegalArgumentException("from' date must not be after 'to' date");
        List<Expense> expenses = expenseRepository.findByUserAndCreatedDateBetween(getUser(), from, to);
        log.info("Expense details are fetched from date: {}, to date: {}", from, to);
        return expenses.stream().map(this::mapToExpenseResponse).toList();
    }

    private String getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }
    
    private User getUser() {
        Optional<User> user = userRepository.findByEmail(getAuthenticatedUser());
        if (user.isEmpty())
            throw new IllegalStateException("Authenticated user not found in database");
        return user.get();
    }

    private Expense mapToExpenseEntity(ExpenseRequest expenseReq) {
        User user = getUser();

        return new Expense(expenseReq.getCategory(),
               expenseReq.getAmount(),
               expenseReq.getDescription(),
               expenseReq.getCreatedDate(),
               user);
    }

    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        return new ExpenseResponse(expense.getExpenseId(),
                expense.getCategory(),
                expense.getAmount(),
                expense.getDescription(),
                expense.getCreatedDate());
    }

}