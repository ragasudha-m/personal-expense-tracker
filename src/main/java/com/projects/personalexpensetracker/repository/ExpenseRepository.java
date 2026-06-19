package com.projects.personalexpensetracker.repository;

import com.projects.personalexpensetracker.entity.Expense;
import com.projects.personalexpensetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
        List<Expense> findByUser(User user);
        List<Expense> findByUserAndCategory(User user, String category);
        Optional<Expense> findByUserAndExpenseId(User user, Long expenseId);
        List<Expense> findByUserAndCreatedDateBetween(User user, LocalDate from, LocalDate to);
}
