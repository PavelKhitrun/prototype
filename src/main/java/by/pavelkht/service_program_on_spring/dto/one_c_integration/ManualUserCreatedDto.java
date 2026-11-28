package by.pavelkht.service_program_on_spring.dto.one_c_integration;

public record ManualUserCreatedDto(
        Long userId,
        String inn,
        String kpp,
        String name,
        String email,
        String phone,
        String legalAddress,
        String message
) {
}
