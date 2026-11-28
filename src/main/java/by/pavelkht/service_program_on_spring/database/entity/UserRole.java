package by.pavelkht.service_program_on_spring.database.entity;

import org.springframework.security.core.GrantedAuthority;

/**
 * Роли пользователя
 */

public enum UserRole implements GrantedAuthority {
    USER,
    ADMIN;

    @Override
    public String getAuthority() {
        return name();
    }
}
