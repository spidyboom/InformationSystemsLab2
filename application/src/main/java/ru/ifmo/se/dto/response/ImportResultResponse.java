package ru.ifmo.se.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportResultResponse {
    private Long historyId;
    private int importedCount;
    private String message;
}