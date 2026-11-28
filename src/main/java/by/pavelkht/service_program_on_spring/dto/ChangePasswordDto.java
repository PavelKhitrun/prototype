package by.pavelkht.service_program_on_spring.dto;

import by.pavelkht.service_program_on_spring.validator.IsEnteredPasswordMatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


/**
DTO для смены пароля пользователя.
Приходит с фронта от пользователя
 */

@IsEnteredPasswordMatch
public record ChangePasswordDto(
        @NotBlank String
        currentPassword,

        @NotBlank
        @Size(min = 6, message = "Минимум 6 символов")
        String newPassword,

        @NotBlank
        @Size(min = 6, message = "Минимум 6 символов")
        String confirmPassword
) {
}
