package ru.ifmo.se.mapper;

import org.mapstruct.Mapper;
import ru.ifmo.se.dto.response.UserResponse;
import ru.ifmo.se.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}