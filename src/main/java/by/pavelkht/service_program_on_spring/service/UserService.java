package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.TaskManagerUserDetails;
import by.pavelkht.service_program_on_spring.database.entity.User;
import by.pavelkht.service_program_on_spring.database.entity.UserRole;
import by.pavelkht.service_program_on_spring.database.repository.*;
import by.pavelkht.service_program_on_spring.dto.*;
import by.pavelkht.service_program_on_spring.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.*;

/**
 * Сервис для работы с пользователями
 */

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserProfileMapper userProfileMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public TaskManagerUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user =  userRepository
                .findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Failed to login " + username));

        List<SimpleGrantedAuthority> userAuthority = new ArrayList<>();
        userAuthority.add(new SimpleGrantedAuthority(user.getRole().name()));

        return new TaskManagerUserDetails(
                user.getId(),
                user.getLogin(),
                user.getPassword(),
                userAuthority
        );
    }

    public UserProfileDto getUserProfile(Long userId) {
        // Получить профиль пользователя и отдать на фронт
        return userRepository
                .findById(userId)
                .map(userProfileMapper::mapFrom)
                .orElseThrow();
    }

    public void create(UserAdminRequestDto dto) {
        //Создание нового пользователя. Только АДМИН!!! Строгое создание пользователей в роли USER!!!
        userRepository
                .save(User
                        .builder()
                        .role(UserRole.USER)
                        .name(dto.name())
                        .inn(dto.inn())
                        .kpp(dto.kpp())
                        .legalAddress(dto.legalAddress())
                        .phone(dto.phone())
                        .email(dto.email())
                        .login(dto.login())
                        .password(passwordEncoder.encode(dto.password()))
                        .build()
                );
    }

    public void updateProfile(Long userId, UpdateProfileDto updateProfileDto) {
        // Обновление данных в кабинете пользователя
        userRepository
                .findById(userId).ifPresent(user -> {
                    if (!user.getLogin().equals(updateProfileDto.login())){
                        if (userRepository.existsByLogin(updateProfileDto.login())){
                            // Проверить есть ли еще пользователь с таким логином.
                            // Если пользователь существует, тогда используй другой логин.
                            throw new IllegalStateException("Такой логин использовать нельзя. Необходимо выбрать другой логин.");
                        }
                        user.setLogin(updateProfileDto.login());
                    }
                    if (!user.getEmail().equals(updateProfileDto.email())){
                        if (userRepository.existsByEmail(updateProfileDto.email())){
                            // Проверить есть ли еще пользователь с таким email.
                            // Если пользователь существует, тогда используй другой email.
                            throw new IllegalStateException("Такой email использовать нельзя. Необходимо выбрать другой email.");
                        }
                        user.setEmail(updateProfileDto.email());
                    }
                    user.setPhone(updateProfileDto.phone());
                    userRepository.save(user);
                });
    }

    public void updateAllProfile(Long userId, UserAdminRequestDto dto) {
        // Обновить пользователя, в том числе с паролем. Пользуется Админ!!!
        userRepository
                .findById(userId)
                .ifPresent(user -> {
                    user.setLogin(dto.login());
                    user.setName(dto.name());
                    user.setPhone(dto.phone());
                    user.setEmail(dto.email());
                    if (dto.password() != null) {
                        user.setPassword(passwordEncoder.encode(dto.password()));
                    }
                    userRepository.save(user);
                });
    }

    public void updatePassword(Long userId, ChangePasswordDto changePasswordDto) {
        // Изменения пароля пользователя

        String currentPassword = changePasswordDto.currentPassword();
        String newPassword = changePasswordDto.newPassword();

        userRepository
                .findById(userId)
                .ifPresent(user -> {
                    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                        // Контрольная проверка текущего пароля в базе и введенного пользователем текущего пароля
                        throw new IllegalStateException("Текущий пароль введен не верно!");
                    }
                    user.setPassword(passwordEncoder.encode(newPassword));
                    userRepository.save(user);
                });

    }

    public Page<UserProfileDto> getAllUsers(int page, int size, String query) {
        // Получить всех пользователей с пагинацией и фильтрацией по запросу пользователя
        Specification<User> spec = matchesQuery(query);
        Page<User> userPage = userRepository
                .findAll(spec, PageRequest.of(page, size));
        return userPage
                .map(userProfileMapper::mapFrom);
    }

    public void delete(Long userId) {
        // Данный метод удаляет пользователя по id Только АДМИНИСТРАТОР!!!
        if (!userRepository.existsById(userId)) {
            throw new IllegalStateException("Такого пользователя не существует!");
        }
        userRepository.deleteById(userId);
    }

    private static Specification<User> matchesQuery(String query) {
        //Вспомогательный метод для формирования Specification объекта и построения запроса
        return (root, q, cb) -> {
            if (query == null || query.isBlank()) return null;
            String like = "%" + query.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("email")), like),
                    cb.like(cb.lower(root.get("phone")), like),
                    cb.like(cb.lower(root.get("login")), like),
                    cb.like(cb.lower(root.get("name")), like)
            );
        };
    }
}
