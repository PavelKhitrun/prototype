package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
Гарантийная рекламация
*/


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_warranty", schema = "public")
public class Warranty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    @Column(name = "serial_number")
    private String serialNumber;

    @Column(name = "date_sale")
    private LocalDate dateOfSale;

    @Column(name = "operating_hours")
    private Integer operatingHours;

    @Column(name = "oil_level")
    private String oilLevel;

    @Column(name = "oil_condition")
    private String oilCondition;

    @Column(name = "reason")
    private String reason;

    @Column(name = "description_defect")
    private String descriptionDefect;

    @Column(name = "files")
    private String files;

    @OneToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(name = "repair_cost", precision = 12, scale = 2)
    private BigDecimal repairCost;

    @Column(name = "rejection_act_file")
    private String rejectionActFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warranty_report_id")
    private WarrantyReport warrantyReport;
}
