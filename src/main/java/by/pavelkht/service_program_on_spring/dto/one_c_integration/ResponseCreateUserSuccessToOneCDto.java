package by.pavelkht.service_program_on_spring.dto.one_c_integration;

/**
 * DTO возвращается в 1С после успешного создания пользователя.
 * */

public record ResponseCreateUserSuccessToOneCDto(
          Long userId,
          String oneCGuid,
          String login,
          String temporaryPassword,
          Boolean isNewUser,
          String message
) {
}
