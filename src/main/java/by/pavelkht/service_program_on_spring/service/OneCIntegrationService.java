package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.*;
import by.pavelkht.service_program_on_spring.database.repository.*;
import by.pavelkht.service_program_on_spring.dto.ClaimDto;
import by.pavelkht.service_program_on_spring.dto.PartItemDto;
import by.pavelkht.service_program_on_spring.dto.WarrantyDescriptionDto;
import by.pavelkht.service_program_on_spring.dto.one_c_integration.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Сервис обработки 1С - интерграции
 */

@Service
@RequiredArgsConstructor
@Transactional
public class OneCIntegrationService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final WarrantyRepository warrantyRepository;
    private final OrderPartRepository orderPartRepository;
    private final WarrantyReportRepository warrantyReportRepository;
    private final RejectActService rejectActService;
    private final PartRepository partRepository;
    private final PasswordEncoder passwordEncoder;

    public List<OrderOneCDto> getAllNewOrders() {
        // Метод отдает все заказы со статусом NEW
        // 1C после получения должна промаркировать заказы в статус OrderProcessingStatus.UPLOADED
        // что бы не грузить повторно!

        return orderRepository
                .findByProcessing(OrderProcessingStatus.NEW)
                // Получаю все заказы со статусом NEW
                .stream()
                .map(order -> {
                    // Получаю пользователя по заказу
                    var user = order.getUser();
                    return new OrderOneCDto(
                            // Упакую заказ в OrderOneCDto
                            order.getId(),
                            order.getOrderDate(),
                            order.getStatus().name(),
                            order.getProcessing().name(),
                            user.getOneCGuid(),
                            user.getInn(),
                            user.getKpp(),
                            user.getName(),
                            user.getPhone(),
                            user.getEmail(),
                            orderPartRepository
                                    // Получаю запчасти в заказе
                                    .findByOrder_Id(order.getId())
                                    .stream()
                                    .map(orderPart -> {
                                        var part = orderPart.getPart();
                                        return new PartItemDto(
                                                part.getId(),
                                                part.getName(),
                                                part.getArticle(),
                                                part.getPrice(),
                                                orderPart.getQuantity()
                                        );
                                    })
                                    .toList(),
                            warrantyRepository
                                    // Если это гарантийный заказ, то будет приложено описание
                                    .findWarrantyByOrder_Id(order.getId())
                                    .map(warranty ->
                                            new WarrantyDescriptionDto(
                                                    warranty.getEquipment().getName(),
                                                    warranty.getSerialNumber(),
                                                    warranty.getDateOfSale(),
                                                    warranty.getOperatingHours(),
                                                    warranty.getOilLevel(),
                                                    warranty.getOilCondition(),
                                                    warranty.getReason(),
                                                    warranty.getDescriptionDefect()
                                            )
                                    ).orElse(null)
                    );
                })
                .toList();
    }

    public void markOrdersAsUnderReview(List<Long> orderIds) {
        // Данный метод меняет статус заказа с NEW на UPLOADED (т.е. загружен в 1С)

        orderIds.forEach(orderId -> {
            orderRepository
                    .findById(orderId)
                    .ifPresent(order -> {
                        order.setProcessing(OrderProcessingStatus.UPLOADED);
                        orderRepository.save(order);
                    });
        });
    }

    public void updateShippingInfo(Long orderId, ShippingInfoOneCDto dto) {
        // Обновление данных о доставке заказа: трек-номер, транспортная компания, дата отправки
        orderRepository
                .findById(orderId)
                .ifPresent(order -> {
                    order.setProcessing(OrderProcessingStatus.SHIPPED);
                    order.setShippingCompany(dto.shippingCompany());
                    order.setTrackingNumber(dto.trackingNumber());
                    order.setShippingDate(dto.shippingDate());
                    orderRepository.save(order);
                });
    }

    public void updateWarrantyRepairCost(Long orderId, BigDecimal repairCost) {
        // Устанавливаем сумму за ремонт оборудования
        // Помимо этого, необходимо установить статус заказа WARRANTY_APPROVED
        // Если по заказу будут отправлены запчасти, то дополнительно будет дернут метод updateShippingInfo из 1С
        warrantyRepository
                .findWarrantyByOrder_Id(orderId)
                .ifPresent(warranty -> {
                    warranty.setRepairCost(repairCost);
                    warrantyRepository.save(warranty);
                });
        orderRepository
                .findById(orderId)
                .ifPresent(order -> {
                    order.setProcessing(OrderProcessingStatus.WARRANTY_APPROVED);
                    orderRepository.save(order);
                });
    }

    public void rejectWarranty(Long orderId, WarrantyRejectionOneCDto dto) {
        // Акт отказа в гарантии. Приходит из 1С, что бы СЦ мог скачать и распечатать полученный акт.
        // Должна быть возможность как наличие акта, так и его отсутствие. Задается условиями бизнес логики
        // Должна быть возможность как наличие цены за диагностики, так и ее отсутствие. Задается условиями бизнес логики

        warrantyRepository
                .findWarrantyByOrder_Id(orderId)
                .ifPresent(warranty -> {
                    if (!dto.file().isEmpty()) {
                        // Если файл с актом передан, тогда необходимо его сохранить!
                        warranty.setRejectionActFile(rejectActService.uploadRejectAct(dto.file()));
                    }
                    if (dto.diagnosticCost() != null) {
                        // Если передана стоимость диагностики, установить значение
                        warranty.setRepairCost(dto.diagnosticCost());
                    }
                    warrantyRepository.save(warranty);
                });

        orderRepository
                .findById(orderId)
                .ifPresent(order -> {
                    // Корректировать статус данного заказа и промаркировать отказом в гарантии
                    order.setProcessing(OrderProcessingStatus.WARRANTY_DENIED);
                    orderRepository.save(order);
                });

    }

    public List<ActOneCDto> getAllNewActs() {
        // Получить акты по гарантийным отчетам СЦ за выбранный период
        return warrantyReportRepository
                .findByStatus(ReportStatus.CREATED)
                .stream()
                .map(warrantyReport -> {
                    var user = userRepository
                            .findById(warrantyReport.getUserId())
                            .orElseThrow();

                    return new ActOneCDto(
                            warrantyReport.getId(),
                            warrantyReport.getReportNumber(),
                            warrantyReport.getCreatedAt(),
                            warrantyReport.getDateFrom(),
                            warrantyReport.getDateTo(),
                            warrantyReport.getStatus().name(),
                            warrantyReport.getClaimedAmount(),
                            user.getOneCGuid(),
                            user.getInn(),
                            user.getKpp(),
                            user.getName(),
                            user.getPhone(),
                            user.getEmail(),
                            warrantyRepository
                                    .findByWarrantyReportId(warrantyReport.getId())
                                    .stream()
                                    .map(warranty -> {
                                        return new ClaimDto(
                                                warranty.getId(),
                                                warranty.getOrder().getOrderDate(),
                                                warranty.getEquipment().getName(),
                                                warranty.getSerialNumber(),
                                                warranty.getDescriptionDefect(),
                                                warranty.getRepairCost()
                                        );
                                    })
                                    .toList()
                    );
                })
                .toList();
    }

    public void markActsAsAcceptedToReview(List<ActAckOneCDto> ackList) {
        // Подтвердить получение акта о гарантийном отчете в 1С

        ackList.forEach(item -> {
            warrantyReportRepository
                    .findById(item.actId())
                    .ifPresent(warrantyReport -> {
                        warrantyReport.setStatus(ReportStatus.ACCEPT_TO_REVIEW);
                        warrantyReport.setExternal1cId(item.external1cId());
                        warrantyReportRepository.save(warrantyReport);
                    });
        });
    }

    public void approveAct(Long actId, ActApprovalOneCDto dto) {
        // Установить сумму к выплате и комментарий (опционально) одобренную производителем
        warrantyReportRepository
                .findById(actId)
                .ifPresent(warrantyReport -> {
                    warrantyReport.setApprovedAmount(dto.approvedAmount());
                    if (!dto.comment().isEmpty()) {
                        warrantyReport.setComment1c(dto.comment());
                    }
                    warrantyReport.setStatus(ReportStatus.APPROVED);
                    warrantyReportRepository.save(warrantyReport);
                });
    }

    public void updateParts(List<PartFromOneCDto> inputDtoList) {
        // Данный метод обновляет записи в БД о запчастях, либо добавляет запчасти в БД.
        // Запчасти приходят из 1С.

        // 0. Создаю словарь входных запчастей, где артикул ключ, а PartWithoutIdDto это значение
        Map<String, PartFromOneCDto> inputMap = inputDtoList
                .stream()
                .collect(Collectors.toMap(
                        PartFromOneCDto::article,
                        Function.identity()
                ));

        // 1. Сначала получаю артикулы всех входных запчастей
        List<String> articleInputList = inputMap
                .keySet()
                .stream()
                .toList();

        // 2. Теперь я получу из БД пул запчастей по их артикулам
        Map<String, Part> articlePartMapFromDb = partRepository
                .findByArticleIn(articleInputList)
                .stream()
                .collect(Collectors.toMap(
                        Part::getArticle,
                        Function.identity()
                ));

        // 3. Я хочу собрать итоговый лист запчастей, которые нужно сохранить.
        List<Part> resultList = new ArrayList<>();

        // 3.1 Если запчасти нет в БД, или она отличается от входных данных,
        // тогда добавить запчасть в результат или просто записать запчасть

        inputMap.forEach((article, inputDto) -> {
            Part part = articlePartMapFromDb.get(article);
            if (part == null) {
                // Тот случай, когда запчасти нет в БД
                part = new Part();
                part.setArticle(article);
                part.setName(inputDto.name());
                part.setPrice(inputDto.price());
                part.setStockStatus(inputDto.stockStatus());
                resultList.add(part);
            } else {
                // Тот случай, когда запчасть уже есть в БД
                // Проверка, а изменилось ли что-то?
                boolean nameChanged = !part.getName().equals(inputDto.name());
                boolean priceChanged = part.getPrice().compareTo(inputDto.price()) != 0;
                boolean stockStatusChanged = !Objects.equals(part.getStockStatus(), inputDto.stockStatus());

                if (nameChanged || priceChanged || stockStatusChanged) {
                    // Если были изменения, тогда добавляю запчасть в List для записи
                    part.setName(inputDto.name());
                    part.setPrice(inputDto.price());
                    part.setStockStatus(inputDto.stockStatus());
                    resultList.add(part);
                }
            }
        });

        // 4. Записываем в базу одной пачкой только новые и измененные запчасти
        if (!resultList.isEmpty()) {
            partRepository.saveAll(resultList);
        }
    }

    public List<ManualUserCreatedDto> findManualCreatedUsers(){
        // Найти и отдать пользователей которых администратор завел самостоятельно
        // (пользователь зарегистрирован, но у него нет onec_guid).
        return userRepository
                .findAllByOneCGuidAndRole(null, UserRole.USER)
                .stream()
                .map(user -> {
                    return new ManualUserCreatedDto(
                            user.getId(),
                            user.getInn(),
                            user.getKpp(),
                            user.getName(),
                            user.getEmail(),
                            user.getPhone(),
                            user.getLegalAddress(),
                            "Данный пользователь зарегистрирован администратором вручную"
                    );
                })
                .toList();
    }

    public void setUserGuid(List<OneCGuidUserDto> dtoList){
        dtoList.forEach(dto -> {
            var userId = dto.userId();
            userRepository.findById(userId)
                    .ifPresent(user -> {
                        user.setOneCGuid(dto.oneCGuid());
                        userRepository.save(user);
                    });
        });
    }



    public ResponseCreateUserSuccessToOneCDto createUser(CreateUserFromOneCDto inputDto) {
        // Зарегистрировать нового пользователя. Контрагент приходит из 1С

        // Сначала проверить, вдруг пользователь с таким ИНН заведен вручную
        if (userRepository.existsByInn(inputDto.inn())) {
            // Если пользователь с таким ИНН существует, тогда...
            return userRepository
                    .findByInn(inputDto.inn())
                    .map(user -> {
                        user.setOneCGuid(inputDto.oneCGuid());
                        userRepository.save(user);
                        return new ResponseCreateUserSuccessToOneCDto(
                                user.getId(),
                                inputDto.oneCGuid(),
                                user.getLogin(),
                                null,
                                false,
                                "Пользователю добавлен GUID из 1С"
                        );
                    })
                    .orElseThrow();
        } else {
            // Создаю временный пароль пользователя.
            String tempPassword = UUID.randomUUID().toString().substring(0, 8);

            // Создаю пользователя
            var user = User
                    .builder()
                    .name(inputDto.name())
                    .role(UserRole.USER)
                    .email(inputDto.email())
                    .phone(inputDto.phone())
                    .inn(inputDto.inn())
                    .kpp(inputDto.kpp())
                    .legalAddress(inputDto.legalAddress())
                    .login(inputDto.email())
                    .password(passwordEncoder.encode(tempPassword))
                    .oneCGuid(inputDto.oneCGuid())
                    .build();

            // Сохраняю пользователя
            var userId = userRepository
                    .save(user)
                    .getId();

            // Возвращаю в 1С данные созданного пользователя
            return new ResponseCreateUserSuccessToOneCDto(
                    userId,
                    inputDto.oneCGuid(),
                    user.getLogin(),
                    tempPassword,
                    true,
                    "Пользователь успешно создан"
            );
        }
    }
}
