package com.projeto.backend.services;

import com.projeto.backend.dto.CsvTransactionPreviewResponse;
import com.projeto.backend.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvImportServiceImplTest {

    private CsvImportServiceImpl csvImportService;

    @BeforeEach
    void setUp() {
        csvImportService = new CsvImportServiceImpl();
    }

    @Test
    void shouldParseValidCsvWithHeadersAndConvertBrazilianCurrency() {
        String csvContent = """
                Data,Descricao,Valor
                10/10/2026,Pagamento Cliente,"5.000,00"
                11/10/2026,Conta de Luz,"-150,50"
                """;
        MultipartFile file = new MockMultipartFile(
                "file", "extrato.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        CsvTransactionPreviewResponse response = csvImportService.parseCsvFile(file);

        assertEquals("extrato.csv", response.originalFileName());
        assertEquals(2, response.totalRows());
        assertEquals(2, response.validRows());

        assertEquals(LocalDate.of(2026, 10, 10), response.previewItems().get(0).date());
        assertEquals("Pagamento Cliente", response.previewItems().get(0).description());
        assertEquals(new BigDecimal("5000.00"), response.previewItems().get(0).amount());
        assertEquals(TransactionType.INCOME, response.previewItems().get(0).type());
        assertTrue(response.previewItems().get(0).isValid());

        assertEquals(LocalDate.of(2026, 10, 11), response.previewItems().get(1).date());
        assertEquals("Conta de Luz", response.previewItems().get(1).description());
        assertEquals(new BigDecimal("150.50"), response.previewItems().get(1).amount());
        assertEquals(TransactionType.EXPENSE, response.previewItems().get(1).type());
        assertTrue(response.previewItems().get(1).isValid());
    }

    @Test
    void shouldHandleInvalidRowsGracefully() {
        String csvContent = """
                Data,Descricao,Valor
                data_errada,Salario,5000.00
                11/10/2026,Mercado,valor_invalido
                """;
        MultipartFile file = new MockMultipartFile(
                "file", "extrato.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        CsvTransactionPreviewResponse response = csvImportService.parseCsvFile(file);

        assertEquals(2, response.totalRows());
        assertEquals(0, response.validRows());

        assertFalse(response.previewItems().get(0).isValid());
        assertNotNull(response.previewItems().get(0).errorMessage());

        assertFalse(response.previewItems().get(1).isValid());
        assertNotNull(response.previewItems().get(1).errorMessage());
    }

    @Test
    void shouldParseCsvWithoutHeadersUsingIndexFallback() {
        String csvContent = "Coluna1,Coluna2,Coluna3\n15/10/2026,Venda Balcao,150.00\n";
        MultipartFile file = new MockMultipartFile(
                "file", "extrato_limpo.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        CsvTransactionPreviewResponse response = csvImportService.parseCsvFile(file);

        assertEquals(1, response.totalRows());
        assertEquals(1, response.validRows());
        assertEquals(new BigDecimal("150.00"), response.previewItems().get(0).amount());
        assertTrue(response.previewItems().get(0).isValid());
    }
}