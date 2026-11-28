package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;

/**
 DTO запчасти
 */

public record PartDto (
        Long id,
        String article,
        String name,
        BigDecimal price,
        int numberOnScheme,
        String stockStatus
) {
}
