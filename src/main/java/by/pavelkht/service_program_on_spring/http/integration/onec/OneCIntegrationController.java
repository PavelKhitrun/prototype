package by.pavelkht.service_program_on_spring.http.integration.onec;


import by.pavelkht.service_program_on_spring.dto.one_c_integration.*;
import by.pavelkht.service_program_on_spring.service.OneCIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Контроллер для работы с 1С
 */

@Slf4j
@RestController
@RequestMapping("/api/1c")
@RequiredArgsConstructor
public class OneCIntegrationController {

    private final OneCIntegrationService oneCIntegrationService;

    @GetMapping("/orders/new")
    public ResponseEntity<List<OrderOneCDto>> getOrders(){
        // Отдает все заказы у которых процессинг в статусе NEW
        return ResponseEntity.ok(oneCIntegrationService.getAllNewOrders());
    }

    @PostMapping("/orders/ack")
    public ResponseEntity<?> acknowledgeOrders(@RequestBody List<Long> orderIds) {
        // Принимает массив id заказов и меняет им статус на UPLOADED
        // Так 1С маркирует статусы как "Полученные"
        oneCIntegrationService.markOrdersAsUnderReview(orderIds);
        return ResponseEntity.ok(Map.of(
                "message", "Order upload confirmed"));
    }

    @PostMapping("/orders/{orderId}/shipping")
    public ResponseEntity<?> shipOrders(
            @PathVariable("orderId") Long orderId,
            @RequestBody ShippingInfoOneCDto dto) {
        // Принимает логистические данные из 1С для заказа.
        oneCIntegrationService.updateShippingInfo(orderId, dto);
        return ResponseEntity.ok(Map.of(
                "message", "Shipping Info updated successfully"));
    }

    @PostMapping("/orders/{orderId}/repair-cost")
    public ResponseEntity<?> repairOrders(
            @PathVariable Long orderId,
            @RequestBody BigDecimal repairCost){
        oneCIntegrationService.updateWarrantyRepairCost(orderId, repairCost);
        // Отправляет стоимость проведения ремонта у оборудования
        return ResponseEntity.ok
                (Map.of("message", "Repair cost updated successfully"));
    }


    @PostMapping(value = "/orders/{orderId}/warranty-rejection", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> rejectWarranty(
            @PathVariable Long orderId,
            @ModelAttribute WarrantyRejectionOneCDto dto) {
        oneCIntegrationService.rejectWarranty(orderId, dto);
        // Отказ в гарантии. Отправляет файл с отказом в гарантии - почему производитель считает данный случай
        // НЕ гарантийным. Отправляет стоимость за проведение диагностики.
        return ResponseEntity.ok(Map.of(
                "orderId", orderId,
                "message", "Warranty rejection processed successfully"
        ));
    }

    @GetMapping("/acts/new")
    public ResponseEntity<List<ActOneCDto>> getNewActs() {
        // Получить акты сформированные СЦ за период
        return ResponseEntity.ok(oneCIntegrationService.getAllNewActs());
    }

    @PostMapping("/acts/ack")
    public ResponseEntity<?> acknowledgeActs(@RequestBody List<ActAckOneCDto> ackList) {
        // Подтвердить получение сформированных за период актов
        oneCIntegrationService.markActsAsAcceptedToReview(ackList);
        return ResponseEntity.ok(Map.of("message", "Acts upload confirmed"));
    }

    @PostMapping("/acts/{actId}/approve")
    public ResponseEntity<?> approveAct(
            @PathVariable Long actId,
            @RequestBody ActApprovalOneCDto dto) {
        // Подтверждение суммы по ремонту от производителя
        oneCIntegrationService.approveAct(actId, dto);
        return ResponseEntity.ok(Map.of("message", "Amount approved successfully"));
    }

    @PostMapping("/parts/batch")
    public ResponseEntity<?> uploadParts(@RequestBody List<PartFromOneCDto> partList) {
        // Ручка принимает на вход List запчастей из 1С, и обновляет запчасти в БД
        // List формируется на уровне 1С, отправка пачками по 1000шт.
        oneCIntegrationService.updateParts(partList);
        return ResponseEntity.ok(Map.of("message", "Part upload confirmed"));
    }

    @PostMapping("/clients")
    public ResponseEntity<ResponseCreateUserSuccessToOneCDto> createUser(@RequestBody CreateUserFromOneCDto dto) {
        // Используется, когда менеджер в 1С заводит нового партнёра / сервисный центр и открывает ему доступ к порталу
        return ResponseEntity.ok(oneCIntegrationService.createUser(dto));
    }

    @GetMapping("/clients/new")
    public ResponseEntity<List<ManualUserCreatedDto>> getManuallyCreatedUsers() {
        // Отдать в 1С пользователей, которые были зарегистрированы с руки в ЛК администратором
        return ResponseEntity.ok(oneCIntegrationService.findManualCreatedUsers());
    }

    @PostMapping("/clients/ack")
    public ResponseEntity<?> setOneCUserGuid(@RequestBody List<OneCGuidUserDto> dto){
        oneCIntegrationService.setUserGuid(dto);
        return ResponseEntity.ok(Map.of("message", "User guid updated successfully"));
    }
}
