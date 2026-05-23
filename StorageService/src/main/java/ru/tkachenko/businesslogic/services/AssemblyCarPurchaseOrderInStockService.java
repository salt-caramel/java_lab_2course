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
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.entities.AssemblyOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockCore;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockType;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.CreatedAssemblyOrderInStockState;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockApprovedEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockEventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockRejectedEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderSentForApprovalInStorageOrderInStockEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderCarInStockCoreEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dto.assemblycarpurchaseorderinstock.AssemblyCarPurchaseOrderInStockCoreResponseDTO;
import ru.tkachenko.mapper.assemblycarpurchaseorderinstock.AssemblyCarPurchaseOrderInStockMapper;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Transactional
@Service
@Slf4j
public class AssemblyCarPurchaseOrderInStockService {

    final private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository;
    final private CarInStockInWarehouseJpaRepository carRepository;

    final CarInWarehouseMapper carMapper;
    final private AssemblyCarPurchaseOrderInStockMapper orderMapper;

    final private Keycloak keycloak;
    final private OutboxEventService outboxEventService;
    final private EventConsumerService eventConsumerService;

    final private ObjectMapper objectMapper;

    @Autowired
    public AssemblyCarPurchaseOrderInStockService(CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository,
                                                  CarInStockInWarehouseJpaRepository carRepository,
                                                  CarInWarehouseMapper carMapper,
                                                  AssemblyCarPurchaseOrderInStockMapper orderMapper,
                                                  Keycloak keycloak,
                                                  OutboxEventService outboxEventService,
                                                  EventConsumerService eventConsumerService,
                                                  ObjectMapper objectMapper){
        this.carPurchaseOrderInStockRepository = carPurchaseOrderInStockRepository;
        this.carRepository = carRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.keycloak = keycloak;
        this.outboxEventService = outboxEventService;
        this.eventConsumerService = eventConsumerService;
        this.objectMapper = objectMapper;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public AssemblyCarPurchaseOrderInStockCoreResponseDTO getById(UUID orderId){
        AssemblyOrderCarInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderId)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));

        AssemblyOrderCarInStockCore order = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(order);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public Page<AssemblyCarPurchaseOrderInStockCoreResponseDTO> getAll(Pageable pageable){
        return carPurchaseOrderInStockRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteAssembleOrderInStock(UUID id) {
        carPurchaseOrderInStockRepository.deleteById(id);
    }



    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void readyForIssue(UUID assembleOrderID){
        AssemblyOrderCarInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(assembleOrderID)
                .orElseThrow(()->new EntityNotFoundException("запроса на одобрение складом заказа на машину в наличии по данному айди не найдено"));
        AssemblyOrderCarInStockCore core = orderMapper.toDomain(orderEntity);

        AssemblyOrderInStock order = new AssemblyOrderInStock(core);

        UUID carInStockId = core.getCarInStock().getId();
        CarInStockInWarehouseEntity carEntity = carRepository.findById(carInStockId)
                .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
        CarInWarehouse carInWarehouse = carMapper.toDomain(carEntity);
        if (!carInWarehouse.getFromReserve()){
            order.tryFail();
            throw new DomainValidationException("Машина ранее не была зарезервирована");
        }
        CarInStockInWarehouseEntity newEntity = carMapper.toEntity(carInWarehouse);
        newEntity.setCreatedAt(carEntity.getCreatedAt());
        carRepository.save(newEntity);

        order.tryAssemble();
        core = order.getOrderInStock();

        AssemblyOrderCarInStockCoreEntity newCoreEntity = orderMapper.toEntity(core);
        newCoreEntity.setCreatedAt(carEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newCoreEntity);

        OrderInStockApprovedEvent approvedEvent = new OrderInStockApprovedEvent(core.getSourceOrderId(),  OrderInStockEventType.READY_FOR_ISSUE);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.APPROVE, approvedEvent);
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие одобрения запроса на выдачу машину в наличии на складе сохранено в outbox");
        MDC.clear();

    }

    @RabbitListener(queues = RabbitConfig.ORDER_IN_STOCK_REQUEST_QUEUE)
    public void rabbitListener(String json) {
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с заявками на одобрение на заказы на машины в наличии");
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
                    OrderSentForApprovalInStorageOrderInStockEvent orderInStockEvent = objectMapper.readValue(event.getPayload(), OrderSentForApprovalInStorageOrderInStockEvent.class);
                    OrderInStockEventType eventType = orderInStockEvent.getType();
                    switch (eventType){
                        case OrderInStockEventType.CAR_IN_STOCK_RESERVE -> {
                            reserveCar(orderInStockEvent);
                        }
                        case OrderInStockEventType.READY_FOR_ISSUE -> {
                            saveReadyForIssueRequest(orderInStockEvent);
                        }
                        default -> throw new MyMessageException("Такого подтипа заявки на одобрение на заказ на машину в наличии не предусмотрено");
                    }
                }
                default -> throw new MyMessageException("Такого подтипа событий с заявками на одобрение на заказы на машины в наличии не предусмотрено");
            }
        }catch (JsonProcessingException jsonException){
            log.error("событие, полученное из очереди с заявками на одобрение на заказы на машины в наличии не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь с заявками на одобрение на заказы на машины в наличии не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        }
        finally {
            MDC.clear();
        }

    }

    private void reserveCar(OrderSentForApprovalInStorageOrderInStockEvent event){
        CarInWarehouse carInWarehouse;
        CarInStockInWarehouseEntity carEntity;
        try {
            carEntity = carRepository.findById(event.getCarInStockId())
                    .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
            carInWarehouse = carMapper.toDomain(carEntity);
        }catch (EntityNotFoundException exception){
            OrderInStockRejectedEvent orderInStockRejectedEvent = new OrderInStockRejectedEvent(event.getSourceOrderId(), OrderInStockEventType.CAR_IN_STOCK_RESERVE);
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.REJECT, orderInStockRejectedEvent);
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие отклонения запроса на резерв машины в наличии на складе сохранено в outbox");
            MDC.clear();
            throw exception;
        }

        AssemblyOrderCarInStockCore assemblyOrderInStockCore = AssemblyOrderCarInStockCore
                .builder()
                .sourceOrderId(event.getSourceOrderId())
                .warehouseAdminId(getRandomWarehouseAdmin())
                .carInStock(carInWarehouse)
                .state(new CreatedAssemblyOrderInStockState())
                .type(AssemblyOrderCarInStockType.CAR_IN_STOCK_RESERVE)
                .build();

        AssemblyOrderCarInStockCoreEntity orderCoreEntity = orderMapper.toEntity(assemblyOrderInStockCore);
        carPurchaseOrderInStockRepository.save(orderCoreEntity);

        AssemblyOrderInStock orderInStock = new AssemblyOrderInStock(assemblyOrderInStockCore);

        if (!carInWarehouse.reserveCar()){
            orderInStock.tryFail();
            OrderInStockRejectedEvent orderInStockRejectedEvent = new OrderInStockRejectedEvent(event.getSourceOrderId(), OrderInStockEventType.CAR_IN_STOCK_RESERVE);
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.REJECT, orderInStockRejectedEvent);
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие отклонения запроса на резерв машины в наличии на складе сохранено в outbox");
            MDC.clear();
        }else {
            orderInStock.tryAssemble();
        }

        CarInStockInWarehouseEntity newCarEntity = carMapper.toEntity(carInWarehouse);
        newCarEntity.setCreatedAt(carEntity.getCreatedAt());
        carRepository.save(newCarEntity);

        AssemblyOrderCarInStockCoreEntity newCoreEntity = orderMapper.toEntity(orderInStock.getOrderInStock());
        newCoreEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newCoreEntity);

        OrderInStockApprovedEvent orderInStockApprovedEvent = new OrderInStockApprovedEvent(event.getSourceOrderId(), OrderInStockEventType.CAR_IN_STOCK_RESERVE);
        EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.APPROVE, orderInStockApprovedEvent);
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие одобрения запроса на резерв машины в наличии на складе сохранено в outbox");
        MDC.clear();

    }

    private void saveReadyForIssueRequest(OrderSentForApprovalInStorageOrderInStockEvent event){
        CarInStockInWarehouseEntity carEntity = carRepository.findById(event.getCarInStockId())
                .orElseThrow(()->new EntityNotFoundException("машины в наличии с данным айди не найдено"));
        CarInWarehouse carInWarehouse = carMapper.toDomain(carEntity);

        AssemblyOrderCarInStockCore assemblyOrderInStock = AssemblyOrderCarInStockCore
                .builder()
                .sourceOrderId(event.getSourceOrderId())
                .warehouseAdminId(getRandomWarehouseAdmin())
                .carInStock(carInWarehouse)
                .state(new CreatedAssemblyOrderInStockState())
                .type(AssemblyOrderCarInStockType.READY_FOR_ISSUE)
                .build();
        AssemblyOrderCarInStockCoreEntity coreEntity = orderMapper.toEntity(assemblyOrderInStock);
        carPurchaseOrderInStockRepository.save(coreEntity);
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
