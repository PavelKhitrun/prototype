package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.Order;
import by.pavelkht.service_program_on_spring.database.entity.OrderPart;
import by.pavelkht.service_program_on_spring.database.entity.OrderStatus;
import by.pavelkht.service_program_on_spring.database.repository.OrderPartRepository;
import by.pavelkht.service_program_on_spring.database.repository.OrderRepository;
import by.pavelkht.service_program_on_spring.database.repository.WarrantyRepository;
import by.pavelkht.service_program_on_spring.dto.OrderProcessingStatusDto;
import by.pavelkht.service_program_on_spring.dto.PaidAccountOrderDto;
import by.pavelkht.service_program_on_spring.dto.PartItemDto;
import by.pavelkht.service_program_on_spring.dto.WarrantyAccountOrderDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис для работы с заказами пользователя
 */

@Service
@RequiredArgsConstructor
@Transactional
public class AccountOrderService {
    private final OrderRepository orderRepository;
    private final WarrantyRepository warrantyRepository;
    private final OrderPartRepository orderPartRepository;

    @Value("${app.storage.documents-dir}")
    private String documentsStorageDir;

    public List<WarrantyAccountOrderDto> getWarrantyOrders(Long userId) {
        // Метод формирует список гарантийных заказов пользователя по его id

        List<WarrantyAccountOrderDto> warrantyAccountOrders = new ArrayList<>();

        // 1. Получаю все гарантийные заказы пользователя и кладу их в List<Order> orderList
        List<Order> orderList = orderRepository.findByUser_IdAndStatus(userId, OrderStatus.WARRANTY);


        // 2. Итерируюсь по массиву гарантийных заказов List<Order> OrderList
        // и заполняю WarrantyAccountOrderDto, добавляя его в List
        for (Order order : orderList) {
            //Получаю для данного заказа описание из таблицы order_warranty
            var warranty = warrantyRepository.findWarrantyByOrder_Id(order.getId()).orElseThrow();

            // Получаю список запчастей для выбранного заказа из order_part_list
            var orderPartList = orderPartRepository.findByOrder_Id(order.getId());
            var partItemDtoList = (List<PartItemDto>) getPartsAndTotalCostFromOrderPart(orderPartList)
                    .get("partItemDtoList");

            // Создаю объект warrantyAccountOrderDto которой положу в итоговый список.
            // Именно этот объект и будет выдан на фронт.
            var warrantyAccountOrderDto = new WarrantyAccountOrderDto(
                    order.getId(),
                    order.getOrderDate(),
                    order.getStatus(),
                    new OrderProcessingStatusDto(
                            order.getProcessing().name(),
                            order.getProcessing().getTitle(),
                            order.getProcessing().getColor()
                    ),
                    warranty.getEquipment().getName(),
                    warranty.getSerialNumber(),
                    warranty.getReason(),
                    warranty.getDescriptionDefect(),
                    warranty.getRepairCost(),
                    warranty.getRejectionActFile(),
                    order.getShippingCompany(),
                    order.getTrackingNumber(),
                    order.getShippingDate(),
                    partItemDtoList
            );
            warrantyAccountOrders.add(warrantyAccountOrderDto);
        }
        return warrantyAccountOrders;
    }

    public List<PaidAccountOrderDto> getPaidOrders(Long userId) {
        // Метод формирует список платных заказов пользователя по его id

        List<PaidAccountOrderDto> paidAccountOrders = new ArrayList<>();

        // 1. Получаю все платные заказы пользователя и кладу их в List<Order> orderList
        List<Order> orderList = orderRepository.findByUser_IdAndStatus(userId, OrderStatus.PAID);

        // 2. Итерируюсь по массиву платных заказов List<Order> OrderList
        // и заполняю PaidAccountOrderDto, добавляя его в List
        for (Order order : orderList) {

            // Получаю список запчастей для выбранного заказа из order_part_list
            var orderPartList = orderPartRepository.findByOrder_Id(order.getId());
            var result = getPartsAndTotalCostFromOrderPart(orderPartList);
            BigDecimal totalAmount = (BigDecimal) result.get("totalAmount");
            List<PartItemDto> partItemDtoList = (List<PartItemDto>) result.get("partItemDtoList");

            // Создаю объект PaidAccountOrderDto которой положу в итоговый список.
            // Именно этот объект и будет выдан на фронт.
            var paidAccountOrderDto = new PaidAccountOrderDto(
                    order.getId(),
                    order.getOrderDate(),
                    new OrderProcessingStatusDto(
                            order.getProcessing().name(),
                            order.getProcessing().getTitle(),
                            order.getProcessing().getColor()
                    ),
                    totalAmount,
                    order.getShippingCompany(),
                    order.getTrackingNumber(),
                    order.getShippingDate(),
                    partItemDtoList
            );

            paidAccountOrders.add(paidAccountOrderDto);
        }

        return paidAccountOrders;
    }

    private Map<String, Object> getPartsAndTotalCostFromOrderPart(List<OrderPart> orderPartList){
        // Вспомогательный метод отдает общую сумму заказа (totalAmount) и
        // список запчастей в заказе (partItemDtoList).

        Map<String, Object> partsAndTotalCostFromOrderPart = new HashMap<>();
        List<PartItemDto> partItemDtoList = new ArrayList<>();
        BigDecimal totalAmount = new BigDecimal("0.0");

        for (OrderPart orderPart : orderPartList) {
            partItemDtoList.add(new PartItemDto(
                    orderPart.getPart().getId(),
                    orderPart.getPart().getName(),
                    orderPart.getPart().getArticle(),
                    orderPart.getPart().getPrice(),
                    orderPart.getQuantity()
            ));
            //Посчитать общую сумму заказа путем произведения стоимости запчасти на её кол-во
            BigDecimal totalPrice =
                    orderPart.getPart().getPrice().multiply(new BigDecimal(orderPart.getQuantity()));
            totalAmount = totalAmount.add(totalPrice);
        }
        partsAndTotalCostFromOrderPart.put("totalAmount", totalAmount);
        partsAndTotalCostFromOrderPart.put("partItemDtoList", partItemDtoList);
        return partsAndTotalCostFromOrderPart;
    }

    public Resource getRejectionActResource(Long orderId) {
        // 1. Ищем запись гарантии по orderId
        var warranty = warrantyRepository.findWarrantyByOrder_Id(orderId)
                .orElseThrow();

        // 2. Проверяем, что файл вообще прикреплен
        String filename = warranty.getRejectionActFile();

        if (filename == null || filename.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Акт об отказе для этого заказа отсутствует");
        }
        try {
            // 3. Находим путь к файлу на диске
            Path filePath = Paths.get(documentsStorageDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            // 4. Проверяем, существует ли он физически на диске
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден на сервере");
            }
            return resource;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка чтения файла", e);
        }
    }

}
