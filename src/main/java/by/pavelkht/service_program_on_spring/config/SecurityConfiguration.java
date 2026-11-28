package by.pavelkht.service_program_on_spring.config;

import by.pavelkht.service_program_on_spring.database.entity.UserRole;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;


/**
 * Конфигурация настройки Spring Security
 * */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    private final String[] availableToEveryone = {
            "/login.html",
            "/api/v1/login",
            "/api/v1/csrf",
            "/1c-simulator.html",
            "/css/**",
            "/js/**",
            "/images/**",
            "/favicon.ico",
            "/v3/api-docs/**",
            "/swagger-ui/**"
    };
    private final String[] availableOnlyAdmin = {
            "/admin.html",
            "/api/v1/admin/**"
    };

    // Создаём обработчик, который принимает сырой токен из заголовка
    CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();

    @Bean
    @Order(1)
    public SecurityFilterChain securityFilterChainIntegration(HttpSecurity http){
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher("/api/1c/**", "/error")
                .authorizeHttpRequests(auth ->
                        auth.anyRequest().permitAll()
                )
                .build();
    }


    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Включаем CSRF
                // securityFilterChain-обработчик, принимает сырое значение токена из заголовка запроса
                // и сравнивает его с тем, что хранится в cookie
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(requestHandler)
                )
                .exceptionHandling(
                        exception ->
                                exception.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .authorizeHttpRequests(auth ->
                        auth
                                // Страницы и ручки доступные всем
                                .requestMatchers( availableToEveryone).permitAll()
                                // Страница админки и админские ручки — только для роли ADMIN
                                .requestMatchers(availableOnlyAdmin).hasAuthority(UserRole.ADMIN.getAuthority())
                                // Все остальные страницы и API требуют аутентификации
                                .anyRequest().authenticated()
                )
                // 👉 Настройка стандартного Form Login
                .formLogin(form -> form
                        .loginPage("/login.html")                  // Страница с вашей формой
                        .loginProcessingUrl("/login")              // URL, куда форма шлет POST (action="/login")
                        .defaultSuccessUrl("/dashboard.html", true) // Куда перенаправлять после успешного входа
                        .failureUrl("/login.html?error")           // Куда перенаправлять при ошибке
                        .permitAll()
                )
                // 👉 Настройка логаута
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
