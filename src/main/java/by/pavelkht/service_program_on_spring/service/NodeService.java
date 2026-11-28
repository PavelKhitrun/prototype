package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.Node;
import by.pavelkht.service_program_on_spring.database.entity.NodeEquipment;
import by.pavelkht.service_program_on_spring.database.entity.NodePart;
import by.pavelkht.service_program_on_spring.database.entity.Part;
import by.pavelkht.service_program_on_spring.database.repository.*;
import by.pavelkht.service_program_on_spring.dto.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * Класс по работе с деталировками
 */

@Service
@RequiredArgsConstructor
@Transactional
public class NodeService {
    private final NodeRepository nodeRepository;
    private final NodePartRepository nodePartRepository;
    private final NodeEquipmentRepository nodeEquipmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final PartRepository partRepository;
    private final NodeImageService nodeImageService;


    public Optional<List<EquipmentNodeDto>> getAllNodeByEquipmentId(Long equipmentId) {
        List<EquipmentNodeDto> equipmentNodeDtoList = new ArrayList<>();

        //Получить список всех деталировок по id оборудования и положить в equipmentNodeDtoList
        nodeEquipmentRepository
                .findAllNodeByEquipment_idOrderBySortAsc(equipmentId)
                .forEach(nodeEquipment -> {
                    var node = nodeEquipment.getNode();
                    equipmentNodeDtoList.add(new EquipmentNodeDto(equipmentId, node.getId(), node.getName(), node.getImage()));
                });

        return Optional.of(equipmentNodeDtoList);
    }

    public Optional<NodePartDto> getAllPartsByNodeId(Long nodeId) {
        List<PartDto> partList = new ArrayList<>();
        var node = nodeRepository.findById(nodeId).get();

        //получаю все запчасти для заданного узла
        nodePartRepository.findAllByNode_Id(nodeId).forEach(nodePart -> {
            var part = nodePart.getPart();
            partList.add(new PartDto(
                    part.getId(),
                    part.getArticle(),
                    part.getName(),
                    part.getPrice(),
                    nodePart.getNumberOnScheme(),
                    part.getStockStatus()
            ));
        });

        return Optional.of(new NodePartDto(node.getName(), node.getImage(), partList));
    }

    public List<NodeDto> findByName(String nodeName) {
        // Найти по имени деталировки
        return nodeRepository.findByNameContainingIgnoreCase(nodeName, Limit.of(10));
    }

    public List<NodeDto> findNotUse() {
        // Найти не задействованные деталировки
        List<NodeDto> notUseList = new ArrayList<>();
        nodeRepository
                .findNotUseNodes()
                .forEach(notUseNode -> {
                    notUseList.add(
                            new NodeDto(
                                    notUseNode.getId(),
                                    notUseNode.getName(),
                                    notUseNode.getImage()
                            )
                    );
                });
        return notUseList;

    }

    public void addNodeToEquipment(Long equipmentId, Long nodeId) {
        // Добавить существующую деталировку для оборудования

        //0. А есть ли уже такая деталировка в оборудовании?
        var nodeEquipment = nodeEquipmentRepository.findNodeEquipmentByEquipmentIdAndNodeId(equipmentId, nodeId);
        if (nodeEquipment != null) {
            throw new IllegalStateException("Данная деталировка уже добавлена в выбранное оборудование!");
        }

        var equipment = equipmentRepository.findById(equipmentId).get();
        var node = nodeRepository.findById(nodeId).get();
        nodeEquipmentRepository
                .save(NodeEquipment
                        .builder()
                        .node(node)
                        .equipment(equipment)
                        .sort(0)
                        .build()
                );
    }

    public void reorderNodes(Long equipmentId, List<Long> nodeIdList) {
        // Изменить последовательность деталировок у конкретного оборудования
        var nodeEquipmentList = nodeEquipmentRepository.findAllByEquipmentId(equipmentId);
        for (int i = 0; i < nodeIdList.size(); i++) {
            Long nodeId = nodeIdList.get(i);
            int sort = i + 1;
            for (var nodeEquipment : nodeEquipmentList) {
                if (nodeEquipment.getNode().getId().equals(nodeId)) {
                    nodeEquipment.setSort(sort * 10);
                }
            }
        }
        nodeEquipmentList.forEach(System.out::println);
        nodeEquipmentRepository.saveAll(nodeEquipmentList);
    }

    public void deleteNodeFromEquipment(Long equipmentId, Long nodeId) {
        // Удалить деталировку из оборудования
        var nodeEquipment = nodeEquipmentRepository.findNodeEquipmentByEquipmentIdAndNodeId(equipmentId, nodeId);
        nodeEquipmentRepository.delete(nodeEquipment);
    }

    public void rename(Long id, String name) {
        // Переименование существующей деталировки
        var node = nodeRepository.findById(id).orElseThrow();
        node.setName(name);
        nodeRepository.save(node);
    }

    public void addPartToNode(Long nodeId, Long partId) {
        //Данный метод добавляет запчасть в деталировку

        //0. А нет ли такой запчасти уже в деталировке?
        var nodePartIsExist = nodePartRepository.findByNode_IdAndPart_Id(nodeId, partId);
        if (nodePartIsExist != null) {
            throw new IllegalStateException("Такая запчасть уже добавлена в деталировку!");
        }

        // 1. Получаю деталировку и запчасть по переданным id
        var node = nodeRepository.findById(nodeId).orElseThrow();
        var part = partRepository.findById(partId).orElseThrow();

        // 2. Получу самую большую цифру из заданной деталировки по nodeId, а если ее нет, тогда будет 0
        int lastNumberOnScheme = nodePartRepository
                .findAllByNode_Id(nodeId)
                .stream()
                .map(NodePart::getNumberOnScheme)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        // 3. Создам новый объект NodePart, а номер запчасти на схеме больше на 1 чем тот, что уже есть
        var nodePart = NodePart.builder().part(part).node(node).numberOnScheme(lastNumberOnScheme + 1).build();

        // 4. Сохраняю объект в таблице
        nodePartRepository.save(nodePart);
    }

    public void reorderPartInNode(Long nodeId, List<Long> orderedPartIds) {
        // Данный метод меняет номер на схеме в БД при редактировании в кабинете

        // Перебираю orderedPartIds в цикле. Получаю id запчасти.
        int iteration = 1;
        for (Long partId : orderedPartIds) {
            // Зная id запчасти и nodeId - получаю nodePart
            var nodePart = nodePartRepository.findByNode_IdAndPart_Id(nodeId, partId);

            // Сравню номер из БД с текущим повтором цикла
            if (nodePart.getNumberOnScheme() != iteration) {
                // Если значение из БД отличается, тогда меняю у nodePart него номер на схеме, а после сохраняю в БД
                nodePart.setNumberOnScheme(iteration);
                nodePartRepository.save(nodePart);
            }
            iteration += 1;
        }
    }

    public void deletePartFromNode(Long nodeId, Long partId) {
        // Удаление запчасти из деталировки

        // 1. Удаляю запчасть из деталировки
        var nodePart = nodePartRepository.findByNode_IdAndPart_Id(nodeId, partId);
        if (nodePart != null) {
            nodePartRepository.delete(nodePart);
        }

        // 2. Изменить порядковый номер оставшихся элементов
        var remaining = nodePartRepository.findAllByNode_IdOrderByNumberOnSchemeAsc(nodeId);
        int numberOnScheme = 1;
        for (var element : remaining) {
            element.setNumberOnScheme(numberOnScheme);
            numberOnScheme += 1;
        }
        nodePartRepository.saveAll(remaining);
    }

    public NodeDto create(Long equipmentId, CreateNode createNode) {
        // Создание деталировки для оборудования

        String fileImageName = null;
        var equipment = equipmentRepository.findById(equipmentId).orElseThrow();

        // 1. Файл с картинкой передали? Если да, то надо его обработать
        if (createNode.file() != null) {
            fileImageName = nodeImageService.uploadImage(createNode.file());
        }

        var node = Node.builder().
                image(fileImageName).
                name(createNode.name()).
                build();

        node.setId(nodeRepository.save(node).getId());

        nodeEquipmentRepository.save(
                NodeEquipment
                        .builder()
                        .equipment(equipment)
                        .node(node)
                        .sort(0)
                        .build()
        );
        return new NodeDto(node.getId(), node.getName(), node.getImage());
    }

    public String updateNodeImage(Long nodeId, MultipartFile file) {

        // 1. Файл с картинкой передали?
        if (file == null) {
            throw new IllegalStateException("Ошибка загрузки файла!");
        }

        var node = nodeRepository.findById(nodeId).orElseThrow();
        String oldImageName = node.getImage();
        String newImageName = nodeImageService.reloadImage(oldImageName, file);
        node.setImage(newImageName);
        nodeRepository.save(node);
        return newImageName;
    }

    public void delete(Long nodeId) {
        if (nodeRepository.existsNodeById(nodeId)) {
            nodeRepository.deleteById(nodeId);
        }
    }
}
