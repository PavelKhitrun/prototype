package by.pavelkht.service_program_on_spring.mapper;

import by.pavelkht.service_program_on_spring.database.entity.Equipment;
import by.pavelkht.service_program_on_spring.dto.CategoryDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class CategoryMapper implements Mapper<CategoryDto, Equipment> {

    @Override
    public CategoryDto mapFrom(Equipment equipment) {
        return new CategoryDto(
                equipment.getId(),
                equipment.getName(),
                equipment.getImage(),
                equipment.getDescription(),
                new ArrayList<>());
    }
}
