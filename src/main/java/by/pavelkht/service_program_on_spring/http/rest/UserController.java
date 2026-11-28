package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.database.entity.UserRole;
import by.pavelkht.service_program_on_spring.dto.*;
import by.pavelkht.service_program_on_spring.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;


/**
 * Контроллер работы с пользователями
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/auth/is-admin")
    public boolean isAdmin(@AuthenticationPrincipal UserDetails userDetails) {
        // Показывать кнопку "Панель администратора" только администратору!
        return userDetails.
                getAuthorities().
                contains(UserRole.ADMIN);
    }






}
