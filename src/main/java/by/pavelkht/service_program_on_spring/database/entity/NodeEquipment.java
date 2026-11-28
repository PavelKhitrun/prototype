package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Данная сущность - соединяет оборудование и деталировку.
 * sort - для задания последовательности деталировок внутри оборудования.
 * Получается из таблицы node_equipment.
 **/

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "node_equipment", schema = "public")
public class NodeEquipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id")
    private Node node;

    @Column(name = "sort_order")
    private Integer sort;
}
