package by.pavelkht.service_program_on_spring.dto;

/**
 Деталировка. Отдаем на фронт.
 */
public record NodeDto(
        Long id,
        String name,
        String image
) {
}
