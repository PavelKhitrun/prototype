package by.pavelkht.service_program_on_spring.dto.one_c_integration;

/**
 * DTO возвращается от 1С.
 * Содержит id акта в сервисной программе и id акта в 1С производителя.
 * */

public record ActAckOneCDto(
        Long actId,
        String external1cId
) {
}
