package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUserIdOrderByIdAsc(Long userId);

    Cart findByUserIdAndPartId(Long userId, Long partId);

    void deleteByUserId(Long userId);
}
