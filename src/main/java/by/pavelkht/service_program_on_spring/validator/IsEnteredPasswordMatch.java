package by.pavelkht.service_program_on_spring.validator;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Кастомная аннотация @IsEnteredPasswordMatch для проверки совпадения паролей
 * Только класс, в котором есть поля: newPassword и confirmPassword
 * Аннотация проверяет эти 2 поля и если они отличаются - бросает Exception
 */

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidation.class)
public @interface IsEnteredPasswordMatch {
    String message() default "Пароли должны совпадать!";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
