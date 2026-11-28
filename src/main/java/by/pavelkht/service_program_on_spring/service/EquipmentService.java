package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.Equipment;
import by.pavelkht.service_program_on_spring.database.repository.EquipmentRepository;
import by.pavelkht.service_program_on_spring.database.repository.NodeEquipmentRepository;
import by.pavelkht.service_program_on_spring.database.repository.NodeRepository;
import by.pavelkht.service_program_on_spring.dto.CategoryDto;
import by.pavelkht.service_program_on_spring.dto.CreateEquipmentDto;
import by.pavelkht.service_program_on_spring.dto.RenameEquipmentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для работы с оборудованием
 */

@Service
@RequiredArgsConstructor
@Transactional
public class EquipmentService {
    private final EquipmentRepository equipmentRepository;
    private final CategoryService categoryService;
    private final NodeEquipmentRepository nodeEquipmentRepository;
    private final NodeRepository nodeRepository;
    private final NodeService nodeService;
    private final EquipmentImageService equipmentImageService;

    public void createEquipment(CreateEquipmentDto createEquipment){
        // Метод добавляет оборудование, или категорию в таблицу equipment_list
        // В метод приходит createEquipment и содержит имя и parent_id(кто родитель?), который может быть null
        var equipment = Equipment
                .builder()
                .name(createEquipment.name())
                .parentId(createEquipment.parentId())
                .sort(0)
                .build();
        equipmentRepository.save(equipment);
    }

    public void updateEquipment(Long id, String name, String description, MultipartFile file){
        // Меняет название, описание, фото выбранного оборудования
        equipmentRepository
                .findById(id)
                .ifPresent(equipment -> {
                    // Если передали название, тогда добавить его
                    if (!name.isBlank() && !name.isEmpty()) {
                        equipment.setName(name);
                    }
                    // Если передали описание, тогда добавить его
                    if (!description.isBlank() && !description.isEmpty()) {
                        equipment.setDescription(description);
                    }
                    // Если передали изображение, нужно обработать его
                    if (file != null && !file.isEmpty()) {
                        var newFileName = equipmentImageService.uploadImage(equipment.getImage(), file);
                        equipment.setImage(newFileName);
                    }
                    equipmentRepository.save(equipment);
                });
    }

    public void deleteEquipment(Long id){
        // Метод удаляет оборудование, или категорию.
        // Если это оборудование - тогда очищает связанные с оборудованием деталировки

        // 0. Массив будет хранить все id оборудования и/или категории, которые нужно удалить
        List<Long> equipmentIds = new ArrayList<>();
        equipmentIds.add(id);

        // 1. Соберу по переданному id все id подчиненного оборудования.
        categoryService.findAllCategoriesByParentId(id).forEach(category -> {
            equipmentIds.add(category.id());
            category.children().forEach(childCategory -> {
                equipmentIds.add(childCategory.id());
            });
        });

        // 2. Пройду по собранным Ids, если в node_equipment есть связь - ее нужно удалить
        // В nodeIds сохраню все id деталировок, которые я удалял
        List<Long> nodeIds = new ArrayList<>();
        equipmentIds.forEach(equipmentId -> {
            nodeService.getAllNodeByEquipmentId(equipmentId).get().forEach(node -> {
                nodeIds.add(node.nodeId());
            });
            nodeEquipmentRepository.deleteAllByEquipment_Id(equipmentId);

            // Пройду по собранным, очищу таблицу equipment_list по id собранных элементов
            equipmentRepository.deleteById(equipmentId);
        });

        // 3. Если после удаления, деталировка не участвует в другом оборудовании, тогда ее нужно тоже удалить!
        nodeIds
                .stream()
                .distinct()
                .forEach(nodeId -> {
                    if (!nodeEquipmentRepository.existsByNode_Id(nodeId)){
                        nodeRepository.deleteById(nodeId);
                    }
                });
    }

    public void renameEquipment(Long id, RenameEquipmentDto renameEquipment){
        //Переименование оборудования или категории

        var equipment = equipmentRepository.findById(id).orElseThrow();
        equipment.setName(renameEquipment.name());
        equipmentRepository.save(equipment);
    }

    public void reorder(List<Long> orderedIds){
        // Метод меняет вес элемента внутри категории
        for (int i = 0; i < orderedIds.size(); i++) {
            int newSort = i + 1;
            var equipment = equipmentRepository.findById(orderedIds.get(i)).orElseThrow();
            equipment.setSort(newSort * 10);
            equipmentRepository.save(equipment);
        }
    }

    public void move(Long id, Long targetParentId){
        // Метод меняет родительскую категорию для оборудования, или целой категории.
        var equipment = equipmentRepository.findById(id).orElseThrow();
        equipment.setParentId(targetParentId);
        equipment.setSort(0);
        equipmentRepository.save(equipment);
    }
}
