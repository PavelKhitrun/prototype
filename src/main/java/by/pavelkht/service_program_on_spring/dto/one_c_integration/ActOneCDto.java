package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import by.pavelkht.service_program_on_spring.dto.ClaimDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO отправляет в 1С информацию по акту.
 * */

public record ActOneCDto(
        Long actId,
        String actNumber,
        LocalDateTime createdAt,
        LocalDate dateFrom,
        LocalDate dateTo,
        String status,
        BigDecimal claimedAmount,
        String clientGuid,
        String clientInn,
        String clientKpp,
        String clientName,
        String clientPhone,
        String clientEmail,
        List<ClaimDto> claims
) {
}
