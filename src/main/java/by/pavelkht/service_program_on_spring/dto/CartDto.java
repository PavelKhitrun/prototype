package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Корзина пользователя.
 * Уходит на фронт
*/

public record CartDto(
        Long userId,
        BigDecimal totalPrice,
        List<CartItemDto> items
        ) {
}
