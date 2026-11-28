package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Соединяет заказ и запчасть в заказе, а так же сколько запчастей в заказе.
 * Получаем из таблицы order_part_list
 **/


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_part_list", schema = "public")
public class OrderPart  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_list_id")
    private Part part;

    private Integer quantity;
}
