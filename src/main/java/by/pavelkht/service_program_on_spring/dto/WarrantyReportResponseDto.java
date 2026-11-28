package by.pavelkht.service_program_on_spring.dto;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 DTO уходит на фронт с информацией по гарантийному отчету.
 */

public record WarrantyReportResponseDto(
        Long id,
        String reportNumber,
        LocalDate dateFrom,
        LocalDate dateTo,
        BigDecimal claimedAmount,
        BigDecimal approvedAmount,
        OrderProcessingStatusDto status,
        String comment1C,
        List<ClaimDto> items
) {
}
