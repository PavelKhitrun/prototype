package by.pavelkht.service_program_on_spring.dto;

import by.pavelkht.service_program_on_spring.database.entity.OrderProcessingStatus;
import by.pavelkht.service_program_on_spring.database.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO гарантийного заказа
 * Отображение заказа в Личном кабинете пользователя.
 * */

public record WarrantyAccountOrderDto(
        Long orderId,
        LocalDateTime dateOrder,
        OrderStatus orderStatus,
        OrderProcessingStatusDto processingStatus, // сериализуется в {code, title, color}
        String equipmentName,
        String serialNumber,
        String reason,
        String descriptionDefect,
        BigDecimal repairCost,
        String rejectionActUrl,
        String shippingCompany,
        String trackingNumber,
        LocalDate shippingDate,
        List<PartItemDto> parts
) {}
