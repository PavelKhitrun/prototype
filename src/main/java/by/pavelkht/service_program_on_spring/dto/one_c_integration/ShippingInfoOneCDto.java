package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import java.time.LocalDate;

/**
 * DTO содержит логистические данные отправки заказа.
 * */

public record ShippingInfoOneCDto(
        String shippingCompany,
        String trackingNumber,
        LocalDate shippingDate
) {
}
