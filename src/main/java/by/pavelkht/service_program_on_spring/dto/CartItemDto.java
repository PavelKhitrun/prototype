package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;

/**
 Составная часть корзины пользователя (CartDto)
 Используется для отображения запчастей, кол-ва, общей стоимости внутри корзины пользователя
 */

public record CartItemDto(
        Long partId,
        String article,
        String name,
        BigDecimal price,
        int quantity,
        BigDecimal total
) {
}
