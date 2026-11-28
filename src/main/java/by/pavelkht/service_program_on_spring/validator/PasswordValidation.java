package by.pavelkht.service_program_on_spring.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
/**
 * Реализация кастомной аннотации @IsEnteredPasswordMatch для проверки совпадения паролей
 * Применима для любого DTO у которого есть поля newPassword и confirmPassword
 * Через рефлексию находит значение, проверяет и если пароли не совпадают - бросает IllegalStateException
 */
@Component
public class PasswordValidation implements ConstraintValidator<IsEnteredPasswordMatch, Object> {

    @SneakyThrows
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        String newPassword = "";
        String confirmPassword = "";
        Class<?> clazz = value.getClass();
        // Получил класс, итерируюсь по полям класса.
        // Ищу newPassword и confirmPassword поля, забираю из них значения.
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getName().equals("newPassword")) {
                newPassword = (String) field.get(value);
            }
            if (field.getName().equals("confirmPassword")) {
                confirmPassword = (String) field.get(value);
            }
        }

        boolean result = (!newPassword.isBlank()) && newPassword.equals(confirmPassword);

        if (result == false) {
            // Брось IllegalStateException если пароли не совпадают
            throw new IllegalStateException("Пароль и подтверждение пароля не совпадают!");
        }

        return result;
    }
}
