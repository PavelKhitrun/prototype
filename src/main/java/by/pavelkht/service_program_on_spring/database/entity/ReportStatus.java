package by.pavelkht.service_program_on_spring.database.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Статус обработки отчета.
 * После статуса CREATED 1С, или другая система должны загрузить отчет в свой реестр для проверки.
 * После успешной загрузки, необходимо, что бы 1С, или другая система поставили статус ACCEPT_TO_REVIEW
 * Остальные статусы выставляет 1С, или другая система.
 */

@Getter
@AllArgsConstructor
public enum ReportStatus {
    NEW ("Черновик", "#64748b"),
    CREATED ("Создан", "#64748b"),
    ACCEPT_TO_REVIEW ("Отправлен на согласование", "#2563eb"),
    APPROVED ("Согласован", "#16a34a"),
    PAID ("Оплачен", "#16a34a"),
    REJECTED ("Отклонен", "#dc2626");

    private final String title;
    private final String color;
}
