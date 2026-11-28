package by.pavelkht.service_program_on_spring.dto.one_c_integration;

import java.math.BigDecimal;

public record PartFromOneCDto(
        String article,
        String name,
        BigDecimal price,
        String stockStatus // null, либо "ON_REQUEST"
) {
}
