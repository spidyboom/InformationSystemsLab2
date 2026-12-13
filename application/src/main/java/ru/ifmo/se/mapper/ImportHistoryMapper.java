package ru.ifmo.se.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.ifmo.se.dto.response.ImportHistoryResponse;
import ru.ifmo.se.model.ImportHistory;

@Mapper(componentModel = "spring")
public interface ImportHistoryMapper {
    @Mapping(source = "user.username", target = "username")
    ImportHistoryResponse toResponse(ImportHistory history);
}