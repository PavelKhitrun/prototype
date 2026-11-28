package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 DTO приходит с фронта при заполнии гарантийной рекламации
 Перепроверить валидациюю!!!!!
 */

public record WarrantyOrderDto(
        @NotBlank
        @NotNull
        Long equipmentId,

        @NotBlank
        @NotNull
        String model,

        @NotBlank
        @NotNull
        String serialNumber,

        @NotBlank
        @NotNull
        String oilLevel,

        @NotBlank
        @NotNull
        String oilCondition,

        @NotBlank
        @NotNull
        @PastOrPresent(message = "Дата продажи может быть только в текущий день, или ранее")
        LocalDate saleDate,

        @PositiveOrZero(message = "Счётчик моточасов не может быть отрицательным")
        Integer operatingHours, // ← Опциональное поле (может быть null)

        @NotBlank
        @NotNull
        String clientReason,

        @NotBlank
        @NotNull
        String defectDescription,

        @NotBlank
        @NotNull
        List<MultipartFile> files
) {
}
