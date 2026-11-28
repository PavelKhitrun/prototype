package by.pavelkht.service_program_on_spring.dto;

import lombok.Builder;

@Builder
public record UserProfileDto(
        Long id,
        String name,
        String inn,
        String kpp,
        String legalAddress,
        String email,
        String phone,
        String login
) {
}
