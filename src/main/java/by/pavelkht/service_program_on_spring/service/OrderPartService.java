package by.pavelkht.service_program_on_spring.service;


import by.pavelkht.service_program_on_spring.database.entity.Cart;
import by.pavelkht.service_program_on_spring.database.entity.Order;
import by.pavelkht.service_program_on_spring.database.entity.OrderPart;
import by.pavelkht.service_program_on_spring.database.repository.OrderPartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Работа с order_part_list: соотносит заказ, запчасть и кол-во запчастей в заказе
 */

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderPartService {
    private final OrderPartRepository orderPartRepository;

    public void saveOrderPart(Order order, List<Cart> cartList) {
        // Метод добавляет в таблицу order_part_list ордер и заказанные запчасти

        List<OrderPart> orderPartList = new ArrayList();
        for (Cart cart : cartList) {
            var orderPart = OrderPart.builder()
                    .order(order)
                    .part(cart.getPart())
                    .quantity(cart.getQuantity())
                    .build();
            orderPartList.add(orderPart);
        }
        orderPartRepository.saveAll(orderPartList);
    }
}
