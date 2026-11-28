package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_list", schema = "public")

/**
 * Информация по гарантийным и платным заказам
 * Получается из таблицы order_list.
 * status - гарантийный, или платные заказы
 * processing: shippingCompany, trackingNumber, shippingDate - приходят из 1С, или иного сервиса по IP
 **/

public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL,  fetch = FetchType.LAZY)
    private User user;

    @Column(name = "date_order")
    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing", nullable = false)
    private OrderProcessingStatus processing;

    @Column(name = "shipping_company")
    private String shippingCompany;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "shipping_date")
    private LocalDate shippingDate;
}
