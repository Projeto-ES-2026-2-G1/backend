package com.projeto.backend.services;

import com.projeto.backend.dto.CsvTransactionPreviewItem;
import com.projeto.backend.dto.CsvTransactionPreviewResponse;
import com.projeto.backend.model.TransactionType;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CsvImportServiceImpl implements CsvImportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public CsvTransactionPreviewResponse parseCsvFile(MultipartFile file) {
        List<CsvTransactionPreviewItem> previewItems = new ArrayList<>();
        int totalRows = 0;
        int validRows = 0;

        try (BufferedReader fileReader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build()
                     .parse(fileReader)) {

            for (CSVRecord csvRecord : csvParser) {
                totalRows++;
                CsvTransactionPreviewItem item = parseRecord(csvRecord);
                if (item.isValid()) {
                    validRows++;
                }
                previewItems.add(item);
            }

        } catch (Exception e) {
            throw new RuntimeException("Falha ao processar o arquivo CSV: " + e.getMessage(), e);
        }

        return new CsvTransactionPreviewResponse(file.getOriginalFilename(), totalRows, validRows, previewItems);
    }

    private CsvTransactionPreviewItem parseRecord(CSVRecord csv) {
        LocalDate date = null;
        String description = "";
        BigDecimal amount = null;
        TransactionType type = null;
        boolean isValid = true;
        String errorMessage = null;

        try {
            String dateStr = csv.isMapped("Data") ? csv.get("Data") : csv.get(0);
            description = csv.isMapped("Descricao") ? csv.get("Descricao") : csv.get(1);
            String amountStr = csv.isMapped("Valor") ? csv.get("Valor") : csv.get(2);

            date = LocalDate.parse(dateStr, DATE_FORMATTER);

            if (amountStr.contains(",") && amountStr.contains(".")) {
                amountStr = amountStr.replace(".", "").replace(",", ".");
            } else if (amountStr.contains(",")) {
                amountStr = amountStr.replace(",", ".");
            }

            amount = new BigDecimal(amountStr);

            if (amount.compareTo(BigDecimal.ZERO) >= 0) {
                type = TransactionType.INCOME;
            } else {
                type = TransactionType.EXPENSE;
                amount = amount.abs();
            }

        } catch (IllegalArgumentException | DateTimeParseException | IndexOutOfBoundsException e) {
            isValid = false;
            errorMessage = "Linha mal formatada. Esperado: Data (dd/MM/yyyy), Descrição, Valor numérico.";
        }

        return new CsvTransactionPreviewItem(date, description, amount, type, isValid, errorMessage);
    }
}