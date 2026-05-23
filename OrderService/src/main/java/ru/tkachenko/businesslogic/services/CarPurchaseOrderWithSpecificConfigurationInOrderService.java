package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.BadRequestException;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCoreInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.PlacedOrderWithSpecificConfigurationState;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.orders.*;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.orderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInOrderJpaRepository;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Transactional
@Service
public class CarPurchaseOrderWithSpecificConfigurationInOrderService {
    final private CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final private CarInStockInOrderJpaRepository carRepository;
    final private CarInOrderInOrderJpaRepository carInOrdersRepository;
    final private ConfigurationInOrderJpaRepository carConfigurationRepository;

    final private CarInOrderMapper carMapper;
    final private CarPurchaseOrderWithSpecificConfigurationInOrderMapper orderMapper;
    final private ConfigurationInOrderMapper configurationMapper;

    final private Keycloak keycloak;
    final private OutboxEventService outboxEventService;
    final private EventConsumerService eventConsumerService;

    final private ObjectMapper objectMapper;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationInOrderService(CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository,
                                                                   CarInStockInOrderJpaRepository carRepository,
                                                                   CarInOrderInOrderJpaRepository carInOrdersRepository,
                                                                   ConfigurationInOrderJpaRepository carConfigurationRepository,
                                                                   CarInOrderMapper carMapper,
                                                                   CarPurchaseOrderWithSpecificConfigurationInOrderMapper orderMapper,
                                                                   ConfigurationInOrderMapper configurationMapper,
                                                                   Keycloak keycloak,
                                                                   OutboxEventService outboxEventService,
                                                                   EventConsumerService eventConsumerService,
                                                                   ObjectMapper objectMapper) {
        this.carPurchaseOrderWithSpecificConfigurationRepository = carPurchaseOrderWithSpecificConfigurationRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.configurationMapper = configurationMapper;
        this.keycloak = keycloak;
        this.outboxEventService = outboxEventService;
        this.eventConsumerService = eventConsumerService;
        this.objectMapper = objectMapper;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO add(CarPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();

        UUID clientId;

        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            if (carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO.getClientId() == null) {
                if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
                    clientId = UUID.fromString(jwt.getSubject());
                } else {
                    throw new BadRequestException("создание заказа на машину со специальной конфигурацией администратором без id клиента в запросе");
                }
            } else {
                clientId = carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO.getClientId();
            }
        } else {
            clientId = UUID.fromString(jwt.getSubject());
        }

        ConfigurationInOrderEntity newConfigurationEntity = carConfigurationRepository.findById(carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO.getSpecificConfigurationId())
                .orElseThrow(() -> new EntityNotFoundException("нет конфигурации с таким айди"));
        ConfigurationInOrder newConfiguration = configurationMapper.toDomain(newConfigurationEntity);

        CarInStockInOrderEntity carInStockInOrderEntity = carRepository.findById(carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO.getCarInStockId())
                .orElseThrow(() -> new EntityNotFoundException("нет машины с таким айди в наличии"));
        CarInOrder carInStock = carMapper.toDomain(carInStockInOrderEntity);

        if (carInStock.getBaseConfiguration().getId() == newConfiguration.getId())
            throw new DomainValidationException("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии");

        List<UserRepresentation> managers = keycloak
                .realm("myrealm")
                .roles()
                .get("MANAGER")
                .getUserMembers();

        UUID managerId = UUID.fromString(managers.get(new Random().nextInt(managers.size())).getId());

        CarInOrder carInOrder = CarInOrder.builder()
                .price(carInStock.getPrice())
                .brand(carInStock.getBrand())
                .model(carInStock.getModel())
                .bodywork(carInStock.getBodywork())
                .fuelType(carInStock.getFuelType())
                .enginePower(carInStock.getEnginePower())
                .engineCapacity(carInStock.getEngineCapacity())
                .gearShiftBox(carInStock.getGearShiftBox())
                .vehicleDrive(carInStock.getVehicleDrive())
                .color(carInStock.getColor())
                .otherBaseConfiguration(carInStock.getBaseConfiguration())
                .otherConfiguration(newConfiguration)
                .build();

        CarInOrderInOrderEntity carInOrderInOrderEntity = carMapper.toCarInOrder(carInOrder);
        carInOrderInOrderEntity = carInOrdersRepository.save(carInOrderInOrderEntity);
        carInOrder = carMapper.toDomain(carInOrderInOrderEntity);

        Price price = new Price(new BigDecimal(0));
        price = price.add(carInOrder.getPrice());
        for (var detail : carInOrder.getConfiguration().getDetails().values()) {
            price = price.add(detail.getPrice());
        }

        CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderCore = CarPurchaseOrderWithSpecificConfigurationCoreInOrder.builder()
                .clientId(clientId)
                .carInOrder(carInOrder)
                .managerId(managerId)
                .carInStockId(carInStock.getId())
                .price(price)
                .state(new PlacedOrderWithSpecificConfigurationState())
                .build();

        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderWithSpecificConfigurationRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);


        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REQUEST, orderMapper.toOrderSentForApprovalOrderWithSpecificConfiguration(orderCore, OrderWithSpecificConfigurationEventType.DETAILS_RESERVE));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие запроса на резервирование деталей для заказа со специализированной конфигурацией на складе сохранено в outbox");
        MDC.clear();

        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO getCarPurchaseOrderWithSpecificConfiguration(UUID orderId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            UUID clientId = UUID.fromString(jwt.getSubject());
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findByIdAndClientId(orderId, clientId)
                    .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        } else {
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderId)
                    .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        }
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderCore = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public Page<CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO> getAll(Pageable pageable) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            return carPurchaseOrderWithSpecificConfigurationRepository.findAllByClientId(UUID.fromString(jwt.getSubject()), pageable)
                    .map(orderMapper::toDomain).map(orderMapper::toResponse);
        }
        return carPurchaseOrderWithSpecificConfigurationRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteOrderWithSpecificConfiguration(UUID id) {
        carInOrdersRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean awaitForPayment(UUID orderID) {
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);
        boolean result = order.tryAwaitPayment();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newOrderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean payment(UUID orderID) {
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);
        boolean result = order.tryPay();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newOrderEntity);

        if (result) {
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REQUEST, orderMapper.toOrderSentForApprovalOrderWithSpecificConfiguration(core, OrderWithSpecificConfigurationEventType.AWAITING_DELIVERY_CAR));
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие запроса на сборку машины для заказа со специализированной конфигурацией на складе сохранено в outbox");
            MDC.clear();
        }

        return result;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean complete(UUID orderID) {
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);
        boolean result = order.tryComplete();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newOrderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public boolean cancel(UUID orderID) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findByIdAndClientId(orderID, UUID.fromString(jwt.getSubject()))
                    .orElseThrow(() -> new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        } else {
            orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                    .orElseThrow(() -> new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder order = new CarPurchaseOrderWithSpecificConfigurationInOrder(core);
        boolean result = order.tryCancel();
        if (!result) return result;
        core = order.getOrderWithSpecificConfiguration();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newOrderEntity);
        return result;
    }

    @RabbitListener(queues = RabbitConfig.ORDER_WITH_SPECIFIC_CONFIGURATION_RESPONSE_QUEUE)
    public void rabbitListener(String json) {
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с ответами на заявки на одобрение заказов на машины со специальной конфигурацией");
        try {
            obj = objectMapper.readTree(json);
            subtype = obj.get("subtype").asText();
        } catch (Exception exception) {
            throw new MyMessageException("событие не получилось сериализовать: " + exception.getMessage());
        }

        String eventIdAsString = obj.get("id").asText();
        UUID eventId = UUID.fromString(eventIdAsString);

        MDC.put("event.id", eventIdAsString);

        if (eventConsumerService.eventIsExists(eventId)) {
            log.info("событие уже было обработано ранее");
            MDC.clear();
            return;
        }

        eventConsumerService.registerEvent(eventId);

        log.info("началась обработка события");

        eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.IN_PROCESS);

        try {
            EventEntity event = objectMapper.readValue(json, EventEntity.class);
            switch (subtype) {
                case "APPROVE" -> {
                    OrderWithSpecificConfigurationApprovedEvent orderWithSpecificConfigurationApprovedEvent = objectMapper.readValue(event.getPayload(), OrderWithSpecificConfigurationApprovedEvent.class);
                    approve(orderWithSpecificConfigurationApprovedEvent);
                }
                case "REJECT" -> {
                    OrderWithSpecificConfigurationRejectedEvent orderWithSpecificConfigurationRejectedEvent = objectMapper.readValue(event.getPayload(), OrderWithSpecificConfigurationRejectedEvent.class);
                    reject(orderWithSpecificConfigurationRejectedEvent);
                }
                default ->
                        throw new MyMessageException("Такого подтипа событий с ответами на заявки на одобрение заказов на машины в наличии не предусмотрено");

            }
        } catch (JsonProcessingException jsonException) {
            log.error("событие, полученное из очереди  с ответами на заявки на одобрение заказов на машины со специальной конфигурацией не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь с ответами на заявки на одобрение заказов на машины со специальной конфигурацией не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        } finally {
            MDC.clear();
        }
    }


    private void approve(OrderWithSpecificConfigurationApprovedEvent orderWithSpecificConfigurationApprovedEvent) {
        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderWithSpecificConfigurationApprovedEvent.getSourceOrderId())
                .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderCore = orderMapper.toDomain(orderCoreEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder orderWithSpecificConfiguration = new CarPurchaseOrderWithSpecificConfigurationInOrder(orderCore);

        switch (orderWithSpecificConfigurationApprovedEvent.getOrderWithSpecificConfigurationEventType()){
            case OrderWithSpecificConfigurationEventType.AWAITING_DELIVERY_CAR -> {
                awaitDelivery(orderWithSpecificConfiguration);
            }
            case OrderWithSpecificConfigurationEventType.DETAILS_RESERVE -> {
                orderWithSpecificConfiguration.tryApproveByWarehouse();
            }
            case OrderWithSpecificConfigurationEventType.READY_FOR_ISSUE -> {
                orderWithSpecificConfiguration.tryReadyForIssue();
            }
            default -> throw new MyMessageException("Такого подтипа заявки на одобрение на заказ на машину со специальной конфигурацией не предусмотрено");
        }

        CarPurchaseOrderWithSpecificConfigurationCoreEntity newEntity = orderMapper.toEntity(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration());
        newEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newEntity);

    }

    private void reject(OrderWithSpecificConfigurationRejectedEvent orderWithSpecificConfigurationRejectedEvent) {

        CarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderWithSpecificConfigurationRejectedEvent.getSourceOrderId())
                .orElseThrow(() -> new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        CarPurchaseOrderWithSpecificConfigurationCoreInOrder orderCore = orderMapper.toDomain(orderCoreEntity);
        CarPurchaseOrderWithSpecificConfigurationInOrder orderWithSpecificConfiguration = new CarPurchaseOrderWithSpecificConfigurationInOrder(orderCore);
        orderWithSpecificConfiguration.tryCancel();
        CarPurchaseOrderWithSpecificConfigurationCoreEntity newEntity = orderMapper.toEntity(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration());
        newEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newEntity);

    }

    private void awaitDelivery(CarPurchaseOrderWithSpecificConfigurationInOrder orderWithSpecificConfiguration){
        boolean result = orderWithSpecificConfiguration.tryAwaitDelivery();

        if (result) {
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REQUEST, orderMapper.toOrderSentForApprovalOrderWithSpecificConfiguration(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration(), OrderWithSpecificConfigurationEventType.READY_FOR_ISSUE));
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие запроса на сборку машины для заказа со специализированной конфигурацией на складе сохранено в outbox");
            MDC.clear();
        }

    }
}
