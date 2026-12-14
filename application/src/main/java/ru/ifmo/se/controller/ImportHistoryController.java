package ru.ifmo.se.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ifmo.se.dto.response.ImportHistoryResponse;
import ru.ifmo.se.service.ImportHistoryService;

import java.util.List;

@RestController
@RequestMapping("/api/import-history")
public class ImportHistoryController {

    private final ImportHistoryService historyService;

    public ImportHistoryController(ImportHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<ImportHistoryResponse>> getHistory() {
        return ResponseEntity.ok(historyService.getHistory());
    }
}