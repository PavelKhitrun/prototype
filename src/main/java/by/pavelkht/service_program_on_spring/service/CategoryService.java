package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.repository.EquipmentRepository;
import by.pavelkht.service_program_on_spring.dto.CategoryDto;
import by.pavelkht.service_program_on_spring.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;


/**
 * Сервис обрабатывает категории
 */

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final EquipmentRepository equipmentRepository;
    private final CategoryMapper categoryMapper;

    public Optional<List<CategoryDto>> findAllCategories() {
        // Найду рут-элементы и положу их в корень категории
        List<CategoryDto> categories = getCategoryDtoList(null);

        //Пройти по рут-элементам, собрать тех, кто ссылается на них
        addChildren(categories);

        return Optional.ofNullable(categories);
    }

    public List<CategoryDto> findAllCategoriesByParentId(Long parentId) {
        List<CategoryDto> categories = getCategoryDtoList(parentId);
        addChildren(categories);
        return categories;
    }

    private void addChildren(List<CategoryDto> childrens) {

        for (CategoryDto children : childrens) {
            children.addChildren(getCategoryDtoList(children.id()));
            if (children.children().size() != 0) {
                // Вызываю рекурсию для заполнения потомков
                addChildren(children.children());
            }
        }
    }

    private List<CategoryDto> getCategoryDtoList(Long id) {
        return equipmentRepository
                .findByParentIdOrderBySortAsc(id)
                .stream()
                .map(categoryMapper::mapFrom)
                .toList();
    }

}
