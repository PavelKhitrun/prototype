package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.User;
import by.pavelkht.service_program_on_spring.database.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> {

    List<User> findAll();

    Page<User> findAll(Specification<User> spec, Pageable pageable);

    List<User> findAllByOneCGuidAndRole(String oneCGuid, UserRole role);

    Optional <User> findByInn(String inn);

    Optional<User> findByLogin(String login);

    Boolean existsByEmail(String email);

    Boolean existsByInn(String inn);

    Boolean existsByLogin(String login);
}
