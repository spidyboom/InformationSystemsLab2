package ru.ifmo.se.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.ifmo.se.security.UserContext;
import ru.ifmo.se.dto.response.ImportHistoryResponse;
import ru.ifmo.se.exception.EntityNotFoundException;
import ru.ifmo.se.mapper.ImportHistoryMapper;
import ru.ifmo.se.model.ImportHistory;
import ru.ifmo.se.model.ImportStatus;
import ru.ifmo.se.model.Role;
import ru.ifmo.se.model.User;
import ru.ifmo.se.repository.ImportHistoryRepository;
import ru.ifmo.se.repository.UserRepository;
import ru.ifmo.se.service.ImportHistoryService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ImportHistoryServiceImpl implements ImportHistoryService {

    private final ImportHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final ImportHistoryMapper historyMapper;
    private final UserContext userContext;

    public ImportHistoryServiceImpl(ImportHistoryRepository historyRepository,
                                    UserRepository userRepository,
                                    ImportHistoryMapper historyMapper,
                                    UserContext userContext) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.historyMapper = historyMapper;
        this.userContext = userContext;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ImportHistory createInProgress(User user) {
        ImportHistory history = new ImportHistory();
        history.setUser(user);
        history.setStatus(ImportStatus.IN_PROGRESS);
        return historyRepository.save(history);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSuccess(Long historyId, int objectsCount) {
        ImportHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new EntityNotFoundException("Запись истории не найдена"));
        history.setStatus(ImportStatus.SUCCESS);
        history.setObjectsCount(objectsCount);
        history.setFinishedAt(LocalDateTime.now());
        historyRepository.save(history);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long historyId) {
        ImportHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new EntityNotFoundException("Запись истории не найдена"));
        history.setStatus(ImportStatus.FAILED);
        history.setFinishedAt(LocalDateTime.now());
        historyRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportHistoryResponse> getHistory() {
        Long currentUserId = userContext.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        List<ImportHistory> histories;

        if (currentUser.getRole() == Role.ADMIN) {
            histories = historyRepository.findAllByOrderByStartedAtDesc();
        } else {
            histories = historyRepository.findByUserOrderByStartedAtDesc(currentUser);
        }

        return histories.stream()
                .map(historyMapper::toResponse)
                .toList();
    }
}