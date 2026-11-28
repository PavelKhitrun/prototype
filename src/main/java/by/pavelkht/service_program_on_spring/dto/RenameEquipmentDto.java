package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 DTO используется при переименовании оборудования.
 */

public record RenameEquipmentDto(
        @NotBlank @Size(max = 255)
        String name
) {
}
