package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

/**
 Создание деталировки.
 Приходит с фронта.
 */

public record CreateNode(
        @NotBlank(message = "Название узла обязательно")
        String name,
        MultipartFile file
) {
}
