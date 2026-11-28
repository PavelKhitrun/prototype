package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.Node;
import by.pavelkht.service_program_on_spring.dto.NodeDto;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NodeRepository extends JpaRepository<Node, Long>{

    List<NodeDto> findByNameContainingIgnoreCase(String name, Limit limit);

    boolean existsNodeById(Long id);

    @Query("""
    select n
    from Node n
    left join NodeEquipment ne on ne.node = n
    where ne is null
    """)
    List<Node> findNotUseNodes();

}
