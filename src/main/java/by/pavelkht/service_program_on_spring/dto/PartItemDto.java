package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;

/**
 DTO запчасти в заказе
 */

public record PartItemDto(
        Long partId,
        String name,
        String article,
        BigDecimal price,
        Integer quantity
) {
}
