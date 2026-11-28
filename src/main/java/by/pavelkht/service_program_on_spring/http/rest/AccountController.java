package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.database.entity.TaskManagerUserDetails;
import by.pavelkht.service_program_on_spring.dto.*;
import by.pavelkht.service_program_on_spring.service.AccountOrderService;
import by.pavelkht.service_program_on_spring.service.WarrantyReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Контроллер аккаунта пользователя
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountOrderService accountOrderService;
    private final WarrantyReportService warrantyReportService;

    @GetMapping("/orders/warranty")
    public ResponseEntity<List<WarrantyAccountOrderDto>> getWarrantyOrders(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails) {
        //Ручка отдает на фронт список заказов пользователя по гарантии
        return ResponseEntity.ok(accountOrderService.getWarrantyOrders(userDetails.getId()));
    }

    @GetMapping("/orders/paid")
    public ResponseEntity<List<PaidAccountOrderDto>> getPaidOrders(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails) {
        //Ручка отдает на фронт список платных заказов пользователя
        return ResponseEntity.ok(accountOrderService.getPaidOrders(userDetails.getId()));
    }

    @GetMapping("/orders/{orderId}/rejection-act")
    public ResponseEntity<Resource> downloadRejectionAct(@PathVariable Long orderId) {
        // Ручка для скачивания пользователем акта об отказе в гарантии
        Resource file = accountOrderService.getRejectionActResource(orderId);
        // Формирование заголовка Content-Disposition:
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(file.getFilename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(file);
    }

    @GetMapping("/warranty-reports/available-claims")
    public ResponseEntity<Map<String, List<ClaimDto>>> loadAvailableClaims(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails,
            @RequestParam(value = "dateFrom") LocalDate dateFrom,
            @RequestParam(value = "dateTo") LocalDate dateTo
    ){
        // Показать не оплаченные рекламации за период
        return ResponseEntity.ok(warrantyReportService.
                getClaimsBySelectedPeriodByUserId(userDetails.getId(), dateFrom, dateTo));
    }

    @PostMapping("/warranty-reports")
    public ResponseEntity<Void> createWarrantyReport(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails,
            @RequestBody CreateWarrantyReportDto dto){
        // Ручка формирует акт по гарантии за выбранный период
        warrantyReportService.createReport(userDetails.getId(), dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/warranty-reports")
    public ResponseEntity<List<WarrantyReportResponseDto>> getWarrantyReportByUserId(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails){
        // Ручка на получение отчетов пользователя
        return ResponseEntity.ok(warrantyReportService.getReportsByUserId(userDetails.getId()));
    }

    @GetMapping("/warranty-reports/{reportId}/download")
    public void downloadWarrantyReport(){
        //Ручка должна отдать пользователю печатную форму акта с его данными
        //Реализовать....
    }


}
