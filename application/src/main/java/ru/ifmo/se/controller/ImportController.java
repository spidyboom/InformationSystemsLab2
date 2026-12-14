package ru.ifmo.se.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.ifmo.se.dto.response.ImportResultResponse;
import ru.ifmo.se.service.ImportService;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }


    @PostMapping
    public ResponseEntity<ImportResultResponse> importFlats(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".txt")) {
            return ResponseEntity.badRequest().build();
        }

        ImportResultResponse result = importService.importFlats(file);
        return ResponseEntity.ok(result);
    }
}