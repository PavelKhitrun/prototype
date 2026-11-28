package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.Order;
import by.pavelkht.service_program_on_spring.database.entity.OrderProcessingStatus;
import by.pavelkht.service_program_on_spring.database.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUser_IdAndStatus(Long userId, OrderStatus status);

    List<Order> findAllByUserIdAndProcessingInAndOrderDateBetween(Long userId, Collection<OrderProcessingStatus> processings, LocalDateTime orderDateAfter, LocalDateTime orderDateBefore);

    List<Order> findByProcessing(OrderProcessingStatus processing);
}
