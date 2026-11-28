package by.pavelkht.service_program_on_spring.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 DTO платного заказа
 Отображение заказа в Личном кабинете пользователя.
 * */

public record PaidAccountOrderDto(
        Long orderId,
        LocalDateTime dateOrder,
        OrderProcessingStatusDto processingStatus,
        BigDecimal totalAmount,
        String shippingCompany,
        String trackingNumber,
        LocalDate shippingDate,
        List<PartItemDto> parts
) {}
