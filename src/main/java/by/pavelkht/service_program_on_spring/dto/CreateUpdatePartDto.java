package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;

/**
 Приходит с фронта при создании новой запчасти.
 * ВАЛИДАЦИЯ ГДЕ????
 **/

public record CreateUpdatePartDto (
        String article,
        String name,
        BigDecimal price
) {
}
