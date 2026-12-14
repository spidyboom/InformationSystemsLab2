package ru.ifmo.se.service;

import ru.ifmo.se.dto.request.RegisterRequest;
import ru.ifmo.se.dto.response.UserResponse;

public interface UserService {
    UserResponse register(RegisterRequest request);
    UserResponse findByUsername(String username);
}