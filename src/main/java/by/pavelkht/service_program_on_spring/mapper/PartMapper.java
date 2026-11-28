package by.pavelkht.service_program_on_spring.mapper;

import by.pavelkht.service_program_on_spring.database.entity.Part;
import by.pavelkht.service_program_on_spring.dto.PartSearchDto;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class PartMapper implements Mapper<PartSearchDto, Part> {

    @Override
    public PartSearchDto mapFrom(Part part) {
        return new PartSearchDto(
                part.getId(),
                part.getArticle(),
                part.getName(),
                part.getPrice()
        );
    }
}
