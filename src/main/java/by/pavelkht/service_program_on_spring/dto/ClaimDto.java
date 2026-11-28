package by.pavelkht.service_program_on_spring.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 DTO подтвержденных рекламаций.
 Отправляется на фронт при формировании отчета для просмотра за выбранный период.
 */
public record ClaimDto(
        Long orderId,
        LocalDateTime dateOrder,
        String equipmentName,
        String serialNumber,
        String defect,
        BigDecimal repairCost
) {
}
