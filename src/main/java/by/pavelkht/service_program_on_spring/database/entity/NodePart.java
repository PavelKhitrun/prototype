package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Данная сущность - соединяет деталировку и запчасть которая входит в деталировку.
 * numberOnScheme - номер на схеме.
 * Получается из таблицы node_equipment.
 **/


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "node_parts", schema = "public")
public class NodePart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "part_id")
    private Part part;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id")
    private Node node;

    @Column(name = "scheme_number")
    private int numberOnScheme;
}
