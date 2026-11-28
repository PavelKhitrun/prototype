package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.database.entity.TaskManagerUserDetails;
import by.pavelkht.service_program_on_spring.dto.WarrantyOrderDto;
import by.pavelkht.service_program_on_spring.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер оформления заказов
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrderService orderService;

    @PostMapping("/paid")
    public ResponseEntity<Void> createPaidOrder(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails) {
        // Создание платного заказа
        orderService.createOrder(userDetails.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/warranty", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> createWarrantyOrder(
            @AuthenticationPrincipal TaskManagerUserDetails userDetails,
            @ModelAttribute WarrantyOrderDto dto) {
        // Создание по гарантии
        orderService.createWarrantyOrder(userDetails.getId(), dto);
        return ResponseEntity.ok().build();
    }

}
