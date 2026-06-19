package com.projects.personalexpensetracker.service;

import com.projects.personalexpensetracker.exception.UserAlreadyExistsException;

public interface UserService {
        void registerUser(String email, String name, String password);
}
