package by.pavelkht.service_program_on_spring.dto;

/**
 * DTO статуса заказа
 * Отображение статуса заказа в Личном кабинете пользователя.
 * !Используется так же для статуса в гарантийных отчетах.
 * ? ПЕРЕИМЕНОВАТЬ ?
 * */


public record OrderProcessingStatusDto(
        String code,
        String title,
        String color
) {
}
