package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.NodePart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NodePartRepository extends JpaRepository<NodePart, Long>  {

    List<NodePart> findAllByNode_Id(Long nodeId);

    NodePart findByNode_IdAndPart_Id(Long nodeId, Long partId);

    List<NodePart> findAllByNode_IdOrderByNumberOnSchemeAsc(Long nodeId);

}
