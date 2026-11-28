package by.pavelkht.service_program_on_spring.dto;

/**
 * DTO приходит от админа при редактировании данных пользователя
 **/

public record UserAdminRequestDto(
        String name,
        String inn,
        String kpp,
        String legalAddress,
        String email,
        String phone,
        String login,
        String password
) {
}
