package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO Для редактирования данных пользователя.
 * Данные поступают с фронта от пользователя
 * Базовая валидация введенных данных + проверки на уровне БД:
 */

public record UpdateProfileDto(
        @NotBlank(message = "Логин обязателен")
        String login,

        @NotBlank(message = "Email обязательно")
        String email,

        String phone
) {
}
