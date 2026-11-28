package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.Part;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface PartRepository extends JpaRepository<Part, Long>,
        JpaSpecificationExecutor<Part> {

    List<Part> findAll(Specification<Part> spec);

    Page<Part> findAll(Specification<Part> spec, Pageable pageable);

    List<Part> findByArticleIn(Collection<String> articles);


}
