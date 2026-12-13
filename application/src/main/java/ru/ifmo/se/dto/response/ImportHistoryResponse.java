package ru.ifmo.se.dto.response;

import lombok.Getter;
import lombok.Setter;
import ru.ifmo.se.model.ImportStatus;
import java.time.LocalDateTime;

@Getter
@Setter
public class ImportHistoryResponse {
    private Long id;
    private String username;
    private ImportStatus status;
    private Integer objectsCount;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}