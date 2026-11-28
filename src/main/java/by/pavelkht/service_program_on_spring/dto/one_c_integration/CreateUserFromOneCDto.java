package by.pavelkht.service_program_on_spring.dto.one_c_integration;

/**
 * DTO приходит из 1С, когда менеджер в 1С заводит нового партнёра / сервисный центр и открывает ему доступ к порталу
 * */

public record CreateUserFromOneCDto(
          String oneCGuid,
          String name,
          String inn,
          String kpp,
          String legalAddress,
          String phone,
          String email
) {
}
