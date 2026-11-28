package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import by.pavelkht.service_program_on_spring.dto.PartItemDto;
import by.pavelkht.service_program_on_spring.dto.WarrantyDescriptionDto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO отправляет данные о заказе в 1С
 * */

public record OrderOneCDto(
        Long orderId,
        LocalDateTime orderDate,
        String orderType,
        String orderProcessingStatus,
        String clientGuid,
        String clientInn,
        String clientKpp,
        String clientName,
        String clientPhone,
        String clientEmail,
        List<PartItemDto> items,
        WarrantyDescriptionDto warrantyDescription
) {
}
