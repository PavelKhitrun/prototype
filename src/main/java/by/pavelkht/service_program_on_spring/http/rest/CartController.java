package by.pavelkht.service_program_on_spring.http.rest;

import by.pavelkht.service_program_on_spring.database.entity.TaskManagerUserDetails;
import by.pavelkht.service_program_on_spring.dto.CartDto;
import by.pavelkht.service_program_on_spring.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Контроллер корзины пользователя
 * */

@Slf4j
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(@AuthenticationPrincipal TaskManagerUserDetails userDetails) {
        // Получить корзину пользователя
        return ResponseEntity.ok(cartService.getCartByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @PostMapping("/add/{partId}")
    public ResponseEntity<Void> addPart(@AuthenticationPrincipal TaskManagerUserDetails userDetails,
                                        @PathVariable("partId") Long partId) {
        // Добавить в корзину запчасть
        cartService.addToCart(userDetails.getId(), partId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/decrease/{partId}")
    public ResponseEntity<Void> decreasePart(@AuthenticationPrincipal TaskManagerUserDetails userDetails,
                                             @PathVariable("partId") Long partId) {
        // Удалить из корзины запчасть, или уменьшить кол-во выбранной запчасти
        cartService.decreaseToCart(userDetails.getId(), partId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/remove/{partId}")
    public ResponseEntity<Void> removePart(@AuthenticationPrincipal TaskManagerUserDetails userDetails,
                                           @PathVariable("partId") Long partId) {
        // Удалить запчасть из корзины с любым количеством
        cartService.deletePositionToCart(userDetails.getId(), partId);
        return ResponseEntity.noContent().build();
    }
}
