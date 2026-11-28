package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import java.math.BigDecimal;

/**
 * DTO возвращает из 1С утвержденную сумму к выплате и комментарий (его может не быть).
 * */

public record ActApprovalOneCDto(
        BigDecimal approvedAmount,
        String comment
) {
}
