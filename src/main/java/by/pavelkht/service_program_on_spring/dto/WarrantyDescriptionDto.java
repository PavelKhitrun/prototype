package by.pavelkht.service_program_on_spring.dto;

import java.time.LocalDate;

public record WarrantyDescriptionDto(
    String equipmentName,
    String serialNumber,
    LocalDate dateOfSale,
    Integer operatingHours,
    String oilLevel,
    String oilCondition,
    String reason,
    String descriptionDefect
) {
}
