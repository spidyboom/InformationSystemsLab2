package ru.ifmo.se.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.ifmo.se.security.UserContext;
import ru.ifmo.se.dto.request.FlatImportData;
import ru.ifmo.se.dto.response.ImportResultResponse;
import ru.ifmo.se.exception.ImportValidationException;
import ru.ifmo.se.model.ImportHistory;
import ru.ifmo.se.model.User;
import ru.ifmo.se.parser.FlatTxtParser;
import ru.ifmo.se.repository.UserRepository;
import ru.ifmo.se.service.FlatService;
import ru.ifmo.se.service.ImportHistoryService;
import ru.ifmo.se.service.ImportService;

import java.io.IOException;
import java.util.List;

@Service
public class ImportServiceImpl implements ImportService {

    private final FlatTxtParser parser;
    private final FlatService flatService;
    private final ImportHistoryService historyService;
    private final UserRepository userRepository;
    private final UserContext userContext;

    public ImportServiceImpl(FlatTxtParser parser,
                             FlatService flatService,
                             ImportHistoryService historyService,
                             UserRepository userRepository,
                             UserContext userContext) {
        this.parser = parser;
        this.flatService = flatService;
        this.historyService = historyService;
        this.userRepository = userRepository;
        this.userContext = userContext;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultResponse importFlats(MultipartFile file) {
        Long currentUserId = userContext.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        ImportHistory history = historyService.createInProgress(currentUser);

        try {
            List<FlatImportData> flats = parser.parse(file.getInputStream());

            int count = 0;
            for (FlatImportData flat : flats) {
                flatService.createFromImport(flat);
                count++;
            }

            historyService.markSuccess(history.getId(), count);

            ImportResultResponse response = new ImportResultResponse();
            response.setHistoryId(history.getId());
            response.setImportedCount(count);
            response.setMessage("Успешно импортировано " + count + " квартир");
            return response;

        } catch (IOException e) {
            historyService.markFailed(history.getId());
            throw new ImportValidationException("Ошибка чтения файла: " + e.getMessage(), e);
        } catch (Exception e) {
            historyService.markFailed(history.getId());
            throw e;
        }
    }
}