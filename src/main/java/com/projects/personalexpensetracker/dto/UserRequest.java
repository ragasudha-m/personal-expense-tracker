package com.projects.personalexpensetracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.Singular;

@Data
@Builder
public class UserRequest {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String name;
    @NotBlank @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
}
