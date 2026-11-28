package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.dto.CategoryDto;
import by.pavelkht.service_program_on_spring.dto.EquipmentNodeDto;
import by.pavelkht.service_program_on_spring.dto.NodePartDto;
import by.pavelkht.service_program_on_spring.service.CategoryService;
import by.pavelkht.service_program_on_spring.service.NodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Контроллер по работе с категориями, деталировками
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final NodeService nodeService;

    @GetMapping("/category")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        // Ручка строит иерархию в категориях
        return ResponseEntity.ok(categoryService.findAllCategories()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @GetMapping("/getNodes/{equipmentId}")
    public ResponseEntity<List<EquipmentNodeDto>> getEquipmentNodes(@PathVariable("equipmentId") Long equipmentId) {
        // Получение деталировок для выбранного оборудования
        return ResponseEntity.ok(nodeService.getAllNodeByEquipmentId(equipmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @GetMapping("/getNodeParts/{nodeId}")
    public ResponseEntity<NodePartDto> getNodeParts(@PathVariable("nodeId") Long nodeId) {
        // Получение запчастей для выбранной деталировки
        return ResponseEntity.ok(nodeService.getAllPartsByNodeId(nodeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }
}
