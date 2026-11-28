package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.database.entity.TaskManagerUserDetails;
import by.pavelkht.service_program_on_spring.dto.ChangePasswordDto;
import by.pavelkht.service_program_on_spring.dto.UpdateProfileDto;
import by.pavelkht.service_program_on_spring.dto.UserProfileDto;
import by.pavelkht.service_program_on_spring.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


/**
 * Контроллер профиль пользователя
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserProfileDto> getUserProfile(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails){
        //Ручка отдает на фронт данные профиля пользователя
        return ResponseEntity.ok(userService.getUserProfile(userDetails.getId()));
    }

    @PutMapping
    public ResponseEntity<Void> updateUserProfile(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails,
            @RequestBody UpdateProfileDto updateProfileDto) {
        // Ручка меняет данные в профиле пользователя.
        // Принимает на вход updateProfileDto и обновляет в базе значения
        // Email пользователя - константа! НЕ меняем!
        userService.updateProfile(userDetails.getId(), updateProfileDto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/password")
    public ResponseEntity<Void> updateUserPassword(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails,
            @Valid @RequestBody ChangePasswordDto changePasswordDto){
        // Ручка меняет пароль в профиле пользователя.
        // Принимает на вход сhangePasswordDto и обновляет в базе значения
        userService.updatePassword(userDetails.getId(), changePasswordDto);
        return ResponseEntity.ok().build();
    }
}
