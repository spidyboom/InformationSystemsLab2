package ru.ifmo.se.dto.response;

import lombok.Getter;
import lombok.Setter;
import ru.ifmo.se.model.Role;

@Getter
@Setter
public class UserResponse {
    private Long id;
    private String username;
    private Role role;
}