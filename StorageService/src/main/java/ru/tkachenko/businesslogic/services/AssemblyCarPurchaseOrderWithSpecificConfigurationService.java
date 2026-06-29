package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;
import org.keycloak.admin.client.Keycloak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.entities.AssemblyCarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderCarWithSpecificConfigurationType;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderWithSpecificConfigurationCore;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.CreatedAssemblyOrderWithSpecificConfigurationState;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.orders.*;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInWarehouseJpaRepository;
import ru.tkachenko.dto.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO;
import ru.tkachenko.mapper.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationMapper;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Transactional
@Service
@Slf4j
public class AssemblyCarPurchaseOrderWithSpecificConfigurationService {
    final private CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final private CarInStockInWarehouseJpaRepository carRepository;
    final private ConfigurationInWarehouseJpaRepository carConfigurationRepository;

    final private CarInWarehouseMapper carMapper;
    final private AssemblyCarPurchaseOrderWithSpecificConfigurationMapper orderMapper;
    final private ConfigurationInWarehouseMapper configurationMapper;

    final private Keycloak keycloak;
    final private OutboxEventService outboxEventService;
    final private EventConsumerService eventConsumerService;

    final private ObjectMapper objectMapper;

    @Autowired
    public AssemblyCarPurchaseOrderWithSpecificConfigurationService(CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationRepository,
                                                                    CarInStockInWarehouseJpaRepository carRepository,
                                                                    ConfigurationInWarehouseJpaRepository carConfigurationRepository,
                                                                    CarInWarehouseMapper carMapper,
                                                                    AssemblyCarPurchaseOrderWithSpecificConfigurationMapper orderMapper,
                                                                    ConfigurationInWarehouseMapper configurationMapper,
                                                                    Keycloak keycloak,
                                                                    OutboxEventService outboxEventService,
                                                                    EventConsumerService eventConsumerService,
                                                                    ObjectMapper objectMapper){
        this.carPurchaseOrderWithSpecificConfigurationRepository = carPurchaseOrderWithSpecificConfigurationRepository;
        this.carRepository = carRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.configurationMapper = configurationMapper;
        this.keycloak = keycloak;
        this.outboxEventService = outboxEventService;
        this.eventConsumerService = eventConsumerService;
        this.objectMapper = objectMapper;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO getCarPurchaseOrderWithSpecificConfiguration(UUID orderId){

        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));

        AssemblyOrderWithSpecificConfigurationCore orderCore = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public Page<AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO> getAll(Pageable pageable){
        return carPurchaseOrderWithSpecificConfigurationRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteOrderWithSpecificConfiguration(UUID id){
        carRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void readyForIssue(UUID orderID){
        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity orderEntity = carPurchaseOrderWithSpecificConfigurationRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину со специальной конфигурацией по данному айди не найдено"));
        AssemblyOrderWithSpecificConfigurationCore core = orderMapper.toDomain(orderEntity);
        AssemblyCarPurchaseOrderWithSpecificConfiguration order = new AssemblyCarPurchaseOrderWithSpecificConfiguration(core);
        boolean result = order.tryAssemble();
        if (!result) throw new DomainValidationException("данная заявка на одбрение складом закза на мащину со специальной конфигурацией не может быть переведена в статус \"одобрена\"");
        core = order.getOrderWithSpecificConfiguration();
        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newOrderEntity);

        OrderWithSpecificConfigurationApprovedEvent approvedEvent = new OrderWithSpecificConfigurationApprovedEvent(core.getSourceOrderId(), OrderWithSpecificConfigurationEventType.READY_FOR_ISSUE);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.APPROVE, approvedEvent);
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие одобрения запроса на выдачу машину со специальной конфигурацией на складе сохранено в outbox");
        MDC.clear();
    }


    @RabbitListener(queues = RabbitConfig.ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_QUEUE)
    public void rabbitListener(String json) {
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с заявками на одобрение на заказы на машины со специальной конфигурацией");
        try {
            obj = objectMapper.readTree(json);
            subtype = obj.get("subtype").asText();
        } catch (Exception exception) {
            throw new MyMessageException("событие не получилось сериализовать: " + exception.getMessage());
        }

        String eventIdAsString = obj.get("id").asText();
        UUID eventId = UUID.fromString(eventIdAsString);

        MDC.put("event.id", eventIdAsString);

        if (eventConsumerService.eventIsExists(eventId)){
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
                case "REQUEST" -> {
                    OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent orderWithSpecificConfigurationEvent = objectMapper.readValue(event.getPayload(), OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent.class);
                    OrderWithSpecificConfigurationEventType eventType = orderWithSpecificConfigurationEvent.getType();
                    switch (eventType){
                        case OrderWithSpecificConfigurationEventType.DETAILS_RESERVE -> {
                            reserveDetails(orderWithSpecificConfigurationEvent);
                        }
                        case OrderWithSpecificConfigurationEventType.AWAITING_DELIVERY_CAR -> {
                            awaitingDeliveryCar(orderWithSpecificConfigurationEvent);
                        }
                        case OrderWithSpecificConfigurationEventType.READY_FOR_ISSUE -> {
                            saveReadyForIssue(orderWithSpecificConfigurationEvent);
                        }
                        default -> throw new MyMessageException("Такого подтипа заявки на одобрение на заказ на машину со специальной конфигурацией не предусмотрено");
                    }
                }
                default -> throw new MyMessageException("Такого подтипа событий с заявками на одобрение на заказы на машины со специальной конфигурацией не предусмотрено");
            }
        }catch (JsonProcessingException jsonException){
            log.error("событие, полученное из очереди с заявками на одобрение на заказы на машины со специальной конфигурацией не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь с заявками на одобрение на заказы на машины со специальной конфигурацией не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        }
        finally {
            MDC.clear();
        }

    }

    private void reserveDetails(OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent event){
        ConfigurationInWarehouse configuration;
        CarInWarehouse carInWarehouse;
        ConfigurationInWarehouseEntity configurationEntity;
        try{
            configurationEntity = carConfigurationRepository.findById(event.getConfigurationId())
                    .orElseThrow(()->new EntityNotFoundException("конфигурации с данным айди не найдено"));
            configuration = configurationMapper.toDomain(configurationEntity);
            CarInStockInWarehouseEntity carEntity = carRepository.findById(event.getCarInStockId())
                    .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
            carInWarehouse = carMapper.toDomain(carEntity);
        }catch (EntityNotFoundException exception){
            OrderWithSpecificConfigurationRejectedEvent orderWithSpecificConfigurationRejectedEvent =
                    new OrderWithSpecificConfigurationRejectedEvent(event.getSourceOrderId(), OrderWithSpecificConfigurationEventType.DETAILS_RESERVE);
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REJECT, orderWithSpecificConfigurationRejectedEvent);
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие отклонения запроса на резерв машины со специальной конфигурацией на складе сохранено в outbox");
            MDC.clear();
            throw exception;
        }

        AssemblyOrderWithSpecificConfigurationCore assemblyOrderWithSpecificConfigurationCore = AssemblyOrderWithSpecificConfigurationCore
                .builder()
                .sourceOrderId(event.getSourceOrderId())
                .warehouseAdminId(getRandomWarehouseAdmin())
                .carInStock(carInWarehouse)
                .configuration(configuration)
                .state(new CreatedAssemblyOrderWithSpecificConfigurationState())
                .type(AssemblyOrderCarWithSpecificConfigurationType.DETAILS_RESERVE)
                .build();

        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = orderMapper.toEntity(assemblyOrderWithSpecificConfigurationCore);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderCoreEntity);

        AssemblyCarPurchaseOrderWithSpecificConfiguration orderWithSpecificConfiguration = new AssemblyCarPurchaseOrderWithSpecificConfiguration(assemblyOrderWithSpecificConfigurationCore);

        boolean canReserve = true;
        for (DetailInWarehouse detail: configuration.getDetails().values()){
            canReserve = canReserve && detail.canReserve();
            if (!canReserve) break;
        }

        if (!canReserve){
            orderWithSpecificConfiguration.tryFail();
            OrderWithSpecificConfigurationRejectedEvent orderWithSpecificConfigurationRejectedEvent =
                    new OrderWithSpecificConfigurationRejectedEvent(event.getSourceOrderId(), OrderWithSpecificConfigurationEventType.DETAILS_RESERVE);
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REJECT, orderWithSpecificConfigurationRejectedEvent);
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие отклонения запроса на резерв деталей для заказа со специальной конфигурацией на складе сохранено в outbox");
            MDC.clear();
        }

        try {
            for (DetailInWarehouse detail : configuration.getDetails().values()){
                detail.reserve();
            }
        }catch (DomainValidationException domainValidationException){
            orderWithSpecificConfiguration.tryFail();
            OrderWithSpecificConfigurationRejectedEvent orderWithSpecificConfigurationRejectedEvent =
                    new OrderWithSpecificConfigurationRejectedEvent(event.getSourceOrderId(), OrderWithSpecificConfigurationEventType.DETAILS_RESERVE);
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.REJECT, orderWithSpecificConfigurationRejectedEvent);
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие отклонения запроса на резерв деталей для заказа со специальной конфигурацией на складе сохранено в outbox");
            MDC.clear();
            throw domainValidationException;
        }

        ConfigurationInWarehouseEntity newConfigurationEntity = configurationMapper.toEntity(configuration);
        newConfigurationEntity.setCreatedAt(configurationEntity.getCreatedAt());
        carConfigurationRepository.save(newConfigurationEntity);

        orderWithSpecificConfiguration.tryAssemble();
        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity newCoreEntity = orderMapper.toEntity(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration());
        newCoreEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newCoreEntity);

        OrderWithSpecificConfigurationApprovedEvent orderWithSpecificConfigurationApprovedEvent = new OrderWithSpecificConfigurationApprovedEvent(event.getSourceOrderId(), OrderWithSpecificConfigurationEventType.DETAILS_RESERVE);
        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.APPROVE, orderWithSpecificConfigurationApprovedEvent);
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие одобрения запроса на резерв деталей для заказа со специальной конфигурацией на складе сохранено в outbox");
        MDC.clear();
    }

    private void awaitingDeliveryCar(OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent event){
        ConfigurationInWarehouseEntity configurationEntity = carConfigurationRepository.findById(event.getConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("конфигурации с данным айди не найдено"));
        ConfigurationInWarehouse configuration = configurationMapper.toDomain(configurationEntity);
        CarInStockInWarehouseEntity carEntity = carRepository.findById(event.getCarInStockId())
                .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
        CarInWarehouse carInWarehouse = carMapper.toDomain(carEntity);

        AssemblyOrderWithSpecificConfigurationCore assemblyOrderWithSpecificConfigurationCore = AssemblyOrderWithSpecificConfigurationCore
                .builder()
                .sourceOrderId(event.getSourceOrderId())
                .warehouseAdminId(getRandomWarehouseAdmin())
                .carInStock(carInWarehouse)
                .configuration(configuration)
                .state(new CreatedAssemblyOrderWithSpecificConfigurationState())
                .type(AssemblyOrderCarWithSpecificConfigurationType.AWAITING_DELIVERY_CAR)
                .build();

        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity orderCoreEntity = orderMapper.toEntity(assemblyOrderWithSpecificConfigurationCore);
        carPurchaseOrderWithSpecificConfigurationRepository.save(orderCoreEntity);

        AssemblyCarPurchaseOrderWithSpecificConfiguration orderWithSpecificConfiguration = new AssemblyCarPurchaseOrderWithSpecificConfiguration(assemblyOrderWithSpecificConfigurationCore);


        boolean canGetFromReserve = true;

        for (DetailInWarehouse detail: configuration.getDetails().values()){
            canGetFromReserve = canGetFromReserve && detail.canGetFromReserve();
            if (!canGetFromReserve) break;
        }

        if (!canGetFromReserve){
            throw new DomainValidationException("детали ранее не были зарезервированы");
        }

        for (DetailInWarehouse detail: configuration.getDetails().values()){
            detail.getFromReserve();
        }

        configurationEntity = configurationMapper.toEntity(configuration);
        carConfigurationRepository.save(configurationEntity);

        orderWithSpecificConfiguration.tryAssemble();

        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity newCoreEntity = orderMapper.toEntity(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration());
        newCoreEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderWithSpecificConfigurationRepository.save(newCoreEntity);

        OrderWithSpecificConfigurationApprovedEvent approvedEvent = new OrderWithSpecificConfigurationApprovedEvent(orderWithSpecificConfiguration.getOrderWithSpecificConfiguration().getSourceOrderId(), OrderWithSpecificConfigurationEventType.AWAITING_DELIVERY_CAR);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_WITH_SPECIFIC_CONFIGURATION, EventSubtype.APPROVE, approvedEvent);
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие одобрения запроса на ожидание доставки автомобиля со специальной конфигурацией на складе сохранено в outbox");
        MDC.clear();

    }

    private void saveReadyForIssue(OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent event){
        ConfigurationInWarehouseEntity configurationEntity = carConfigurationRepository.findById(event.getConfigurationId())
                .orElseThrow(()->new EntityNotFoundException("конфигурации с данным айди не найдено"));
        ConfigurationInWarehouse configuration = configurationMapper.toDomain(configurationEntity);
        CarInStockInWarehouseEntity carEntity = carRepository.findById(event.getCarInStockId())
                .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
        CarInWarehouse carInWarehouse = carMapper.toDomain(carEntity);

        AssemblyOrderWithSpecificConfigurationCore assemblyOrderWithSpecificConfigurationCore = AssemblyOrderWithSpecificConfigurationCore
                .builder()
                .sourceOrderId(event.getSourceOrderId())
                .warehouseAdminId(getRandomWarehouseAdmin())
                .carInStock(carInWarehouse)
                .configuration(configuration)
                .state(new CreatedAssemblyOrderWithSpecificConfigurationState())
                .type(AssemblyOrderCarWithSpecificConfigurationType.READY_FOR_ISSUE)
                .build();

        AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity coreEntity = orderMapper.toEntity(assemblyOrderWithSpecificConfigurationCore);
        carPurchaseOrderWithSpecificConfigurationRepository.save(coreEntity);
    }

    private UUID getRandomWarehouseAdmin(){
        List<UserRepresentation> warehouseAdmins = keycloak
                .realm("myrealm")
                .roles()
                .get("WAREHOUSE_ADMIN")
                .getUserMembers();

        UUID warehouseAdminId = UUID.fromString(warehouseAdmins.get(new Random().nextInt(warehouseAdmins.size())).getId());
        return warehouseAdminId;
    }

}
