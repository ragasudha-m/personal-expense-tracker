package com.projects.personalexpensetracker.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    //Primary key for the User (internal)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String name;

    //Unique identifier for each user login(external)
    @Column(unique = true)
    private String email;

    private String password;



    @OneToMany(mappedBy = "user", cascade = CascadeType.PERSIST)
    private List<Expense> expenses;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
}
