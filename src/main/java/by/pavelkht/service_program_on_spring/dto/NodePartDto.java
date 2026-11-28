package by.pavelkht.service_program_on_spring.dto;

import java.util.List;

/**
 Запчасти для конкретной ноды.
 Отдается на фронт в виде полной деталировки, с наименованием, схемой и перечнем запчастей
 */

public record NodePartDto(
        String nodeName,
        String nodeImage,
        List<PartDto> partList) {
}
