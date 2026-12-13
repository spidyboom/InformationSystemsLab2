package ru.ifmo.se.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ru.ifmo.se.model.Role;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "username cannot be empty")
    private String username;

    @NotNull(message = "role is mandatory")
    private Role role;
}