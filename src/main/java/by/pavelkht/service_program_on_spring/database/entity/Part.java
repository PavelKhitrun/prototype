package by.pavelkht.service_program_on_spring.database.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Список запчастей
 **/

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "part_list", schema = "public")
public class Part {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "serial")
    private Long id;

    @Column(name = "article")
    private String article;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "stock_status")
    private String stockStatus;
}
