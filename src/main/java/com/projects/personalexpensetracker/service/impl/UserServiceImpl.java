package com.projects.personalexpensetracker.service.impl;

import com.projects.personalexpensetracker.entity.User;
import com.projects.personalexpensetracker.exception.UserAlreadyExistsException;
import com.projects.personalexpensetracker.repository.UserRepository;
import com.projects.personalexpensetracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void registerUser(String email, String name, String password) {
            // Implementation for user registration
        if(userRepository.findByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException("Email already exists, Please login");
        }
        String hashedPassword = passwordEncoder.encode(password);
        userRepository.save(new User(name, email, hashedPassword));
    }
}
