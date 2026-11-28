package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

/**
 * DTO приходит из 1С.
 * Содержит или не содержит файл с отказом в гарантии,
 * Стоимость за проведение диагностики.
 * Или может быть вообще пустым.
 * */

public record WarrantyRejectionOneCDto(
        MultipartFile file,
        BigDecimal diagnosticCost
) {
}
