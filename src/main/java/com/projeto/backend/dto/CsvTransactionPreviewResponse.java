package com.projeto.backend.dto;

import java.util.List;

public record CsvTransactionPreviewResponse(
        String originalFileName,
        int totalRows,
        int validRows,
        List<CsvTransactionPreviewItem> previewItems
) {
}