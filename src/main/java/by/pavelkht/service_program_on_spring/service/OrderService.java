package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.*;
import by.pavelkht.service_program_on_spring.database.repository.*;
import by.pavelkht.service_program_on_spring.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для обработки заказов пользователя
 */


@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderPartService orderPartService;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final WarrantyRepository  warrantyRepository;
    private final ZipArchiveService zipArchiveService;


    public void createOrder(Long userId){
        // Данный метод создает заказ пользователя

        // Получаю корзину пользователя
        List<Cart> cartList = cartRepository.findByUserIdOrderByIdAsc(userId);
        if (cartList.isEmpty()){
            throw new IllegalStateException("Ваша корзина пуста. Добавьте товары перед оформлением!");
        }

        // Формирую запись в Order_List для данного ордера
        User user = cartList
                .stream()
                .findFirst()
                .get()
                .getUser();

        var order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PAID)
                .processing(OrderProcessingStatus.NEW)
                .build();

        order.setId(orderRepository.save(order).getId());

        // Формирую для этого заказа список заказанных запчастей (Order_Part_List) с привязкой к ордеру
        orderPartService.saveOrderPart(order,  cartList);

        //После формирования заказа очищаю корзину пользователя
        cartRepository.deleteByUserId(userId);
    }

    public void createWarrantyOrder(Long userId, WarrantyOrderDto warrantyOrderDto){
        //Обработка заказа по гарантии

        // 0. Проверка того, что ввел пользователь!
        // Реализовать!

        // 1. Создать новый ордер в order_list
        var user = userRepository.findById(userId).orElseThrow();

        var order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.WARRANTY)
                .processing(OrderProcessingStatus.NEW)
                .build();

        order.setId(orderRepository.save(order).getId());

        // 2. Есть ли что-то в корзине при оформлении? Если есть - добавить записи в order_part_list
        List<Cart> cartList = cartRepository.findByUserIdOrderByIdAsc(user.getId());
        if (!cartList.isEmpty()){
            orderPartService.saveOrderPart(order,  cartList);
        }

        // 2.1 Если есть что-то в корзине, самое время ее очистить...
        cartRepository.deleteByUserId(user.getId());

        // 3. Кладем данные в order_warranty без фото
        var warranty = Warranty.builder()
                .equipment(equipmentRepository.findById(warrantyOrderDto.equipmentId()).orElseThrow())
                .serialNumber(warrantyOrderDto.serialNumber())
                .dateOfSale(warrantyOrderDto.saleDate())
                .operatingHours(warrantyOrderDto.operatingHours())
                .oilLevel(warrantyOrderDto.oilLevel())
                .oilCondition(warrantyOrderDto.oilCondition())
                .reason(warrantyOrderDto.clientReason())
                .descriptionDefect(warrantyOrderDto.defectDescription())
                .order(order)
                .build();

        var savedWarranty = warrantyRepository.save(warranty);

        // 4. Обработка приходящих фото, или файлов...
        if (warrantyOrderDto.files() != null && !warrantyOrderDto.files().isEmpty()) {
            String archiveFileName = null;
            try {
                archiveFileName = zipArchiveService
                        .createZipArchive(warrantyOrderDto.files(), savedWarranty.getId());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            // Записываем имя архива в заказ: "order_42_7f3a9b1c.zip"
            savedWarranty.setFiles(archiveFileName);
            warrantyRepository.save(savedWarranty);
        }
    }


}
