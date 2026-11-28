package by.pavelkht.service_program_on_spring.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "warranty_report")
public class WarrantyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_number", nullable = false)
    private String reportNumber;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "date_from", nullable = false)
    private LocalDate dateFrom;

    @Column(name = "date_to", nullable = false)
    private LocalDate dateTo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "claimed_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal claimedAmount;

    @Column(name = "approved_amount", precision = 12, scale = 2)
    private BigDecimal approvedAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status = ReportStatus.NEW;

    @Column(name = "comment_1c", length = 500)
    private String comment1c;

    @Column(name = "external_1c_id")
    private String external1cId;

    // Двунаправленная связь для удобного чтения всех рекламаций акта:
    @OneToMany(mappedBy = "warrantyReport", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Warranty> claims = new ArrayList<>();
}
