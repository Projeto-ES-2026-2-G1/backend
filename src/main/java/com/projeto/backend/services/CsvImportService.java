package com.projeto.backend.services;

import com.projeto.backend.dto.CsvTransactionPreviewResponse;
import org.springframework.web.multipart.MultipartFile;

public interface CsvImportService {
    CsvTransactionPreviewResponse parseCsvFile(MultipartFile file);
}