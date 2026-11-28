package by.pavelkht.service_program_on_spring.database.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Статусы заказа
 * Для отображения в личном кабинете пользователя.
 * Статус NEW маркирует только что созданный заказ.
 * Маркер для того, что бы 1С, или другая система, загрузили в свой реестр заказ и оператор обработал его.
 * Статус UPLOADED выставляется после успешной загрузки заказа в систему 1С
 * WARRANTY_APPROVED если для устранения дефекта не потребовались запчасти.
 * SHIPPED может быть использован в гарантийном заказе, если для устранения дефекта нужны запчасти.
 * */

@Getter
@AllArgsConstructor
public enum OrderProcessingStatus {
    NEW("Новый заказ", "#f59e0b"),
    UPLOADED("Загружен в 1С","#f59e0b"),
    UNDER_REVIEW("На рассмотрении инженером", "#f59e0b"),
    WARRANTY_APPROVED("Гарантия подтверждена", "#16a34a"),
    WARRANTY_DENIED("В гарантии отказано", "#ef4444"),
    WAITING_PAYMENT("Ожидает оплаты", "#eab308"),
    PAID("Оплачен", "#2563eb"),
    IN_ASSEMBLY("Комплектуется на складе", "#0284c7"),
    SHIPPED("Отправлен", "#8b5cf6"),
    COMPLETED("Выполнен", "#10b981"),
    CANCELED("Отменён", "#64748b");

    private final String title;
    private final String color;

}
