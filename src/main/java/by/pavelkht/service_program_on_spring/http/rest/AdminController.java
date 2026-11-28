package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.dto.*;
import by.pavelkht.service_program_on_spring.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Контроллер администратора
 */

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PartService partService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final NodeService nodeService;


    @GetMapping("/nodes/search")
    public ResponseEntity<List<NodeDto>> findExistNode(@RequestParam("query") String query) {
        // Найти существующую деталировку
        return ResponseEntity.ok(nodeService.findByName(query));
    }

    @PostMapping("/equipment/{equipmentId}/nodes/{nodeId}")
    public ResponseEntity<Void> addNodeToEquipment(
            @PathVariable("equipmentId") Long equipmentId,
            @PathVariable("nodeId") Long nodeId) {
        // Добавить деталировку в оборудование
        nodeService.addNodeToEquipment(equipmentId, nodeId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/equipment/{equipmentId}/nodes/reorder")
    public ResponseEntity<Void> reorderEquipmentNodes(
            @PathVariable("equipmentId") Long equipmentId,
            @RequestBody List<Long> nodeIdList) {
        // Сохранение порядка (веса) узлов после Drag-and-Drop
        nodeService.reorderNodes(equipmentId, nodeIdList);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/equipment/{id}/details")
    public ResponseEntity<Void> updateEquipmentDetails(
            @PathVariable("id") Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        // Ручка редактирования оборудования (Изменение фото, описания, названия)
        equipmentService.updateEquipment(id, name, description, file);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/equipment/{equipmentId}/nodes/{nodeId}")
    public ResponseEntity<Void> deleteNodeFromEquipment(
            @PathVariable("equipmentId") Long equipmentId,
            @PathVariable("nodeId") Long nodeId) {
        // Удалить деталировку из оборудования
        nodeService.deleteNodeFromEquipment(equipmentId, nodeId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/nodes/{nodeId}")
    public ResponseEntity<Void> renameNode(
            @PathVariable("nodeId") Long nodeId,
            @RequestBody Map<String, String> body) {
        // Переименовать деталировку
        String newName = body.get("name");
        nodeService.rename(nodeId, newName);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/parts/search")
    public ResponseEntity<List<PartSearchDto>> findPart(@RequestParam("query") String query) {
        // Найти запчасть. Искать можно вводя название или артикул
        return ResponseEntity.ok(partService.findByNameOrArticle(query));
    }

    @PostMapping("/nodes/{nodeId}/parts/{partId}")
    public ResponseEntity<Void> addPartToNode(
            @PathVariable("nodeId") Long nodeId,
            @PathVariable("partId") Long partId) {
        // Добавить запчасть в деталировку
        nodeService.addPartToNode(nodeId, partId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/nodes/{nodeId}/parts/reorder")
    public ResponseEntity<Void> reorderPartInNode(
            @PathVariable("nodeId") Long nodeId,
            @RequestBody List<Long> orderedPartIds) {
        // Изменение номера на схеме у выбранной запчасти
        nodeService.reorderPartInNode(nodeId, orderedPartIds);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/nodes/{nodeId}/parts/{partId}")
    public ResponseEntity<Void> deletePartFromNode(
            @PathVariable("nodeId") Long nodeId,
            @PathVariable("partId") Long partId) {
        // Удаление детали из деталировки
        nodeService.deletePartFromNode(nodeId, partId);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/equipment/{equipmentId}/nodes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NodeDto> createNode(
            @PathVariable Long equipmentId,
            @ModelAttribute @Valid CreateNode form) {
        // Создание деталировки для оборудования
        return ResponseEntity.ok(nodeService.create(equipmentId, form));
    }

    @PostMapping(value = "/nodes/{nodeId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateNodeImage(
            @PathVariable Long nodeId,
            @RequestParam("file") MultipartFile file) {
        // Загрузить другое изображение в существующей деталировке
        return ResponseEntity.ok(Map.of("imageUrl", nodeService.updateNodeImage(nodeId, file)));
    }

    @DeleteMapping("/nodes/{nodeId}")
    public ResponseEntity<Void> deleteNode(@PathVariable Long nodeId) {
        // Ручка удаляет деталировку полностью из базы
        nodeService.delete(nodeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/equipment")
    public ResponseEntity<Void> createEquipmentOrCategory(@RequestBody CreateEquipmentDto createEquipment) {
        // Ручка создает раздел или оборудование
        equipmentService.createEquipment(createEquipment);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/equipment/{id}")
    public ResponseEntity<Void> deleteEquipmentOrCategory(@PathVariable("id") Long id) {
        // Удаляет категорию, или оборудование, а так же связанные деталировки для данного оборудования
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/equipment/{id}")
    public ResponseEntity<Void> renameEquipmentOrCategory(
            @PathVariable("id") Long id,
            @RequestBody RenameEquipmentDto renameEquipment) {
        // Ручка переименования названия оборудования или категории
        equipmentService.renameEquipment(id, renameEquipment);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/equipment/reorder")
    public ResponseEntity<Void> reorderEquipment(@RequestBody List<Long> orderedIds) {
        // Изменение порядка внутри категории (Изменение веса)
        equipmentService.reorder(orderedIds);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/equipment/{id}/move")
    public ResponseEntity<Void> moveEquipment(
            @PathVariable Long id,
            @RequestBody MoveEquipmentDto dto) {
        // Изменение родителя (перетащил оборудование(или подкатегорию) внутрь другой категории)
        equipmentService.move(id, dto.targetParentId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/parts")
    public PagedModel<PartSearchDto> findParts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "false") boolean unusedOnly) {
        // Получить список запчастей с пагинацией и фильтром неиспользуемых
        return new PagedModel<>(partService.findParts(page, size, query, unusedOnly));
    }

    @PostMapping("/parts")
    public ResponseEntity<Void> createPart(
            @RequestBody CreateUpdatePartDto dto){
        // Создать запчасть
        partService.create(dto);
        return ResponseEntity.ok().build();
    }

    // Данные методы временно отключаю. Все обновления и удаления запчастей только из 1С
    // Возможно позже придется изменить

//    @PutMapping("/parts/{id}")
//    public ResponseEntity<Void> updatePart(
//            @PathVariable Long id,
//            @RequestBody CreateUpdatePartDto dto){
//        // Отредактировать запчасть
//        partService.update(id, dto);
//        return ResponseEntity.ok().build();
//    }

//    @DeleteMapping("/parts/{id}")
//    public ResponseEntity<Void> deletePart(@PathVariable Long id){
//        // Удалить запчасть
//        partService.delete(id);
//        return ResponseEntity.noContent().build();
//    }

    @GetMapping("/nodes/orphaned")
    public List<NodeDto> getNotUseNodes(){
        // Получить узлы, которые не используются на схемах (Узлы-сироты)
        return nodeService.findNotUse();
    }

    @GetMapping("/users")
    public PagedModel<UserProfileDto> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query) {
        //Получить всех пользователей с пагинацией
        var usersPageDto = userService.getAllUsers(page, size, query);
        return new PagedModel<>(usersPageDto);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(
            @PathVariable Long id,
            @RequestBody UserAdminRequestDto userAdminRequestDto){
        // Редактирование пользователя. СТРОГО АДМИН!!!
        userService.updateAllProfile(id, userAdminRequestDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users")
    public ResponseEntity<Void> createUser(@RequestBody UserAdminRequestDto userAdminRequestDto){
        // Создание пользователя. Доступно строго АДМИНУ!
        userService.create(userAdminRequestDto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
        // Удаление пользователя. Только АДМИН!!!
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
