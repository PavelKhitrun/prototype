package by.pavelkht.service_program_on_spring.dto;


/**
 Изменение положения узла. Может заменить и получать просто из реквеста без создания ДТО?????
*/

public record MoveEquipmentDto(
        Long targetParentId
) {
}
