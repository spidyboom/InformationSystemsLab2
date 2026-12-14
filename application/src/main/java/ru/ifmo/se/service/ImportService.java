package ru.ifmo.se.service;

import org.springframework.web.multipart.MultipartFile;
import ru.ifmo.se.dto.response.ImportResultResponse;

public interface ImportService {
    ImportResultResponse importFlats(MultipartFile file);
}