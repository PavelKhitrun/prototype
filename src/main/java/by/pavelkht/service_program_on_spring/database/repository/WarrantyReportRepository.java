package by.pavelkht.service_program_on_spring.database.repository;

import by.pavelkht.service_program_on_spring.database.entity.ReportStatus;
import by.pavelkht.service_program_on_spring.database.entity.WarrantyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarrantyReportRepository extends JpaRepository<WarrantyReport, Long> {
    List<WarrantyReport> findAllByUserId(Long userId);

    List<WarrantyReport> findByStatus(ReportStatus status);
}
