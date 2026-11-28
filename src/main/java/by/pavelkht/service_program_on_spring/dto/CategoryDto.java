package by.pavelkht.service_program_on_spring.dto;

import java.util.List;

/**
 Для построения категорий оборудования.
 Уходит на фронт
 */

public record CategoryDto(Long id,
                          String name,
                          String image,
                          String description,
                          List<CategoryDto> children) {

    public void addChildren(List<CategoryDto> children) {
        this.children.addAll(children);
    }

}
