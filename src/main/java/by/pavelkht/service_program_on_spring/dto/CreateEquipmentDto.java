package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.NotBlank;

/**
 Создание оборудования или раздела.
 Приходит с фронта.
 */

public record CreateEquipmentDto(
        @NotBlank(message = "Название обязательно")
        String name,
        Long parentId // может быть null, если создаётся в корень
) {
}
