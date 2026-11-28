package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.OrderProcessingStatus;
import by.pavelkht.service_program_on_spring.database.entity.ReportStatus;
import by.pavelkht.service_program_on_spring.database.entity.WarrantyReport;
import by.pavelkht.service_program_on_spring.database.repository.OrderRepository;
import by.pavelkht.service_program_on_spring.database.repository.WarrantyReportRepository;
import by.pavelkht.service_program_on_spring.database.repository.WarrantyRepository;
import by.pavelkht.service_program_on_spring.dto.ClaimDto;
import by.pavelkht.service_program_on_spring.dto.CreateWarrantyReportDto;
import by.pavelkht.service_program_on_spring.dto.OrderProcessingStatusDto;
import by.pavelkht.service_program_on_spring.dto.WarrantyReportResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 Сервис для работы с гарантийными отчетами
 */

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class WarrantyReportService {
    private final WarrantyReportRepository warrantyReportRepository;
    private final WarrantyRepository warrantyRepository;
    private final OrderRepository orderRepository;

    public Map<String, List<ClaimDto>> getClaimsBySelectedPeriodByUserId(Long userId, LocalDate dateFrom, LocalDate dateTo){
        // Отдает список ClaimDto (отработанные рекламации) за выбранный период
        List<ClaimDto> claimDtoList = new ArrayList<>();

        // 1. Сначала получаю для ВЫБРАННОГО ПОЛЬЗОВАТЕЛЯ список ГАРАНТИЙНЫХ заказов,
        // что бы дата попадала в выбранный пользователем промежуток
        // Даже если в гарантии отказано, необходимо включить рекламацию в отчет.


        var orders =  orderRepository.findAllByUserIdAndProcessingInAndOrderDateBetween(
                userId,
                List.of(OrderProcessingStatus.WARRANTY_APPROVED,
                        OrderProcessingStatus.WARRANTY_DENIED,
                        OrderProcessingStatus.SHIPPED,
                        OrderProcessingStatus.COMPLETED
                ),
                dateFrom.atStartOfDay(),
                dateTo.atTime(23, 59, 59)
        );

        // 2. Итерируюсь по полученным ордерам, создаю ClaimDto и добавляю полученный DTO в claimDtoList
        for (var order : orders) {
            // Получу описание рекламации по выбранному ордеру.
            // В список за период должны пойти такие, которые еще не попадали в предыдущей выкрутке
            // за выбранный период. Следовательно, warrantyReport должен быть null !

            //var warranty = warrantyRepository.findWarrantyByOrderIdAndWarrantyReportIsNull(order.getId()).orElseThrow();
            warrantyRepository.findWarrantyByOrderIdAndWarrantyReportIsNull(order.getId()).ifPresent(warranty -> {
                // Добавлю в итоговый список ClaimDto
                claimDtoList.add( new ClaimDto(
                        order.getId(),
                        order.getOrderDate(),
                        warranty.getEquipment().getName(),
                        warranty.getSerialNumber(),
                        warranty.getReason(),
                        warranty.getRepairCost()
                ));
            });
        }
        return Map.of("claims", claimDtoList);
    }

    public void createReport(Long userId, CreateWarrantyReportDto createWarrantyReportDto){
        // Создание гарантийного отчета

        // 1. Создать warranty_report и заполнить: reportNumber(временный), userId, dateFrom, dateTo,  = 0, status NEW
        var claimedAmount  = new BigDecimal("0.00");

        var report = WarrantyReport
                .builder()
                .reportNumber("")
                .userId(userId)
                .dateFrom(createWarrantyReportDto.dateFrom())
                .dateTo(createWarrantyReportDto.dateTo())
                .claimedAmount(claimedAmount)
                .createdAt(LocalDateTime.now())
                .status(ReportStatus.NEW)
                .build();
        Long reportId = warrantyReportRepository.save(report).getId();
        report.setId(reportId);

        // 2. Сгенерировать reportNumber по формату: "АКТ-2026/10-1", где 1 - это reportId и добавить в report
        report.setReportNumber("АКТ-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM")) + "-" + reportId);

        //3. Находит выбранные Warranty по списку orderIds.
        //Для каждого выбранного Warranty проставляет warranty_report_id.
        //Суммирует их repairCost и проставляет в claimedAmount.
        for (Long orderId : createWarrantyReportDto.orderIds()) {
            var amount = warrantyRepository
                    .findWarrantyByOrder_Id(orderId)
                    .map(warranty -> {
                        warranty.setWarrantyReport(report);
                        BigDecimal result = new BigDecimal("0.00");
                        if (warranty.getRepairCost() != null && !warranty.getRepairCost().equals(BigDecimal.ZERO)) {
                            result = result.add(warranty.getRepairCost());
                        }
                        warrantyRepository.save(warranty);
                        return result;
                    }).orElse(BigDecimal.ZERO);
            // Прибавляю сумму по каждой подтвержденной рекламации
            claimedAmount = claimedAmount.add(amount);
        }

        //Сохраняет запись WarrantyReport со статусом CREATED и общей суммой выплаты по всем рекламациям.
        report.setClaimedAmount(claimedAmount);
        report.setStatus(ReportStatus.CREATED);
        warrantyReportRepository.save(report);
    }

    public List<WarrantyReportResponseDto> getReportsByUserId(Long userId){
        // Получение сформированных актов пользователя и входящих в состав конкретного акта рекламаций.
        List<WarrantyReportResponseDto> result = new ArrayList<>();

        // 1. По userId получаем List<WarrantyReport>
        List<WarrantyReport> warrantyReportList = warrantyReportRepository.findAllByUserId(userId);

        // 2. Заполняем  WarrantyReportResponseDto
        for (WarrantyReport item : warrantyReportList) {
            // Создать и заполнить List<WarrantyReportItemDto>
            List<ClaimDto> ClaimDtoList = new ArrayList<>();

            // Получаю список рекламаций, который привязан конкретно к этому отчету
            var warrantyList = warrantyRepository.findByWarrantyReportId(item.getId());
            for (var  warranty : warrantyList) {
                ClaimDtoList.add(new ClaimDto(
                        warranty.getOrder().getId(),
                        warranty.getOrder().getOrderDate(),
                        warranty.getEquipment().getName(),
                        warranty.getSerialNumber(),
                        warranty.getReason(),
                        warranty.getRepairCost()
                ));
            }

            // Заполнить List<WarrantyReportResponseDto>
            result.add(new WarrantyReportResponseDto(
                    item.getId(),
                    item.getReportNumber(),
                    item.getDateFrom(),
                    item.getDateTo(),
                    item.getClaimedAmount(),
                    item.getApprovedAmount(),
                    new OrderProcessingStatusDto(
                            item.getStatus().name(),
                            item.getStatus().getTitle(),
                            item.getStatus().getColor()
                    ),
                    item.getComment1c(),
                    ClaimDtoList
            ));
        }
        return result;
    }
}
