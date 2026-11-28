package by.pavelkht.service_program_on_spring.dto;

/**
 Получение деталировки для оборудования
 */

public record EquipmentNodeDto(Long equipmentId,
                               Long nodeId,
                               String nodeName,
                               String nodeImage) {
}
