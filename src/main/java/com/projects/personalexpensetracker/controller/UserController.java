package com.projects.personalexpensetracker.controller;


import com.projects.personalexpensetracker.dto.UserRequest;
import com.projects.personalexpensetracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserRequest userDTO) {
        userService.registerUser(userDTO.getEmail(), userDTO.getName(), userDTO.getPassword());
        log.info("User registered successfully with email: {}", userDTO.getEmail());
        return ResponseEntity.ok("User registered successfully");
    }


}
