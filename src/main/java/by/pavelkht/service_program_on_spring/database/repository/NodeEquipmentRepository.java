package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.NodeEquipment;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface NodeEquipmentRepository extends JpaRepository<NodeEquipment, Long>,
        JpaSpecificationExecutor<NodeEquipment> {

    List<NodeEquipment> findAllNodeByEquipment_idOrderBySortAsc(Long equipmentId);

    List<NodeEquipment> findAllByEquipmentId(Long equipmentId);

    List<NodeEquipment> findAll(Specification<NodeEquipment> spec);

    NodeEquipment findNodeEquipmentByEquipmentIdAndNodeId(Long equipmentId, Long nodeId);

    void deleteAllByEquipment_Id(Long equipmentId);

    boolean existsByNode_Id(Long nodeId);


}
