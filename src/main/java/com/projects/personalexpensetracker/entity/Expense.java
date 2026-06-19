package com.projects.personalexpensetracker.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expense")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long expenseId;

    private String category;
    private BigDecimal amount;
    private String description;
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Expense(String category, BigDecimal amount, String description, LocalDate createdDate, User user) {
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.createdDate = createdDate;
        this.user = user;
    }


}
