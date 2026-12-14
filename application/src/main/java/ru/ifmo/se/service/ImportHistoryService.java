package ru.ifmo.se.service;

import ru.ifmo.se.dto.response.ImportHistoryResponse;
import ru.ifmo.se.model.ImportHistory;
import ru.ifmo.se.model.User;

import java.util.List;

public interface ImportHistoryService {
    ImportHistory createInProgress(User user);

    void markSuccess(Long historyId, int objectsCount);

    void markFailed(Long historyId);

    List<ImportHistoryResponse> getHistory();
}