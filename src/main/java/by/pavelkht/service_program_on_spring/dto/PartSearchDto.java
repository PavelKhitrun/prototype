package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;

/**
 DTO для поиска запчастей при редактировании деталировки.
 Приходит на фронт.
 */

public record PartSearchDto(
        Long id,
        String article,
        String name,
        BigDecimal price
) {
}
