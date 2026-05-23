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
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStockInOrder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockInOrderCore;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.orderinstockstates.PlacedOrderInStockState;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockApprovedEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockEventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockRejectedEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.orderinstock.CarPurchaseOrderInStockCoreEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carsinordersrepositories.CarInOrderInOrderJpaRepository;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.carpurchaseorderinstock.CarPurchaseOrderInStockInOrderMapper;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Transactional
@Service
@Slf4j
public class CarPurchaseOrderInStockInOrderService {

    final private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository;
    final private CarInStockInOrderJpaRepository carRepository;
    final private CarInOrderInOrderJpaRepository carInOrdersRepository;

    final CarInOrderMapper carMapper;
    final private CarPurchaseOrderInStockInOrderMapper orderMapper;

    final private Keycloak keycloak;
    final private OutboxEventService outboxEventService;
    final private EventConsumerService eventConsumerService;

    final private ObjectMapper objectMapper;


    @Autowired
    public CarPurchaseOrderInStockInOrderService(CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockRepository,
                                                 CarInStockInOrderJpaRepository carRepository,
                                                 CarInOrderInOrderJpaRepository carInOrdersRepository,
                                                 CarInOrderMapper carMapper,
                                                 CarPurchaseOrderInStockInOrderMapper orderMapper,
                                                 Keycloak keycloak,
                                                 OutboxEventService outboxEventService,
                                                 EventConsumerService eventConsumerService,
                                                 ObjectMapper objectMapper){
        this.carPurchaseOrderInStockRepository = carPurchaseOrderInStockRepository;
        this.carRepository = carRepository;
        this.carInOrdersRepository = carInOrdersRepository;
        this.carMapper = carMapper;
        this.orderMapper = orderMapper;
        this.keycloak = keycloak;
        this.outboxEventService = outboxEventService;
        this.eventConsumerService = eventConsumerService;
        this.objectMapper = objectMapper;
    }
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO add(CarPurchaseOrderInStockCoreRequestDTO carPurchaseOrderInStockCoreRequestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();

        UUID clientId;

        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))){
            if (carPurchaseOrderInStockCoreRequestDTO.getClientId() == null) {
                if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
                    clientId = UUID.fromString(jwt.getSubject());
                }else{
                    throw new BadRequestException("создание заказа на машину в наличии администратором без id клиента в запросе");
                }
            }
            else {
                clientId = carPurchaseOrderInStockCoreRequestDTO.getClientId();
            }
        }else{
            clientId = UUID.fromString(jwt.getSubject());
        }

        CarInStockInOrderEntity carInStock = carRepository.findById(carPurchaseOrderInStockCoreRequestDTO.getCarId())
                .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));

        List<UserRepresentation> managers = keycloak
                .realm("myrealm")
                .roles()
                .get("MANAGER")
                .getUserMembers();

        UUID managerId = UUID.fromString(managers.get(new Random().nextInt(managers.size())).getId());

        CarInOrder car = carMapper.toDomain(carInStock);
        car.setId(null);
        CarInOrderInOrderEntity carInOrderInOrderEntity = carMapper.toCarInOrder(car);
        carInOrderInOrderEntity = carInOrdersRepository.save(carInOrderInOrderEntity);
        car = carMapper.toDomain(carInOrderInOrderEntity);

        Price price = new Price(new BigDecimal(0));
        price = price.add(car.getPrice());
        for (var detail : car.getConfiguration().getDetails().values()){
            price = price.add(detail.getPrice());
        }

        CarPurchaseOrderInStockInOrderCore orderCore = CarPurchaseOrderInStockInOrderCore.builder()
                .id(null)
                .clientId(clientId)
                .carInOrder(car)
                .managerId(managerId)
                .carInStockId(carPurchaseOrderInStockCoreRequestDTO.getCarId())
                .price(price)
                .state(new PlacedOrderInStockState())
                .build();

        CarPurchaseOrderInStockCoreEntity orderCoreEntity = orderMapper.toEntity(orderCore);
        orderCoreEntity = carPurchaseOrderInStockRepository.save(orderCoreEntity);
        orderCore = orderMapper.toDomain(orderCoreEntity);

        return orderMapper.toResponse(orderCore);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO getById(UUID orderId){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderInStockCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))){
            UUID clientId = UUID.fromString(jwt.getSubject());
            orderEntity = carPurchaseOrderInStockRepository.findByIdAndClientId(orderId, clientId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderInStockRepository.findById(orderId)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderInStockInOrderCore order = orderMapper.toDomain(orderEntity);
        return orderMapper.toResponse(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public Page<CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO> getAll(Pageable pageable){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))){
            return carPurchaseOrderInStockRepository.findAllByClientId(UUID.fromString(jwt.getSubject()), pageable)
                    .map(orderMapper::toDomain).map(orderMapper::toResponse);
        }
        return carPurchaseOrderInStockRepository.findAll(pageable)
                .map(orderMapper::toDomain).map(orderMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteOrderInStock(UUID id){
        carPurchaseOrderInStockRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean approveByManager(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockInOrderCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);
        boolean result = order.tryApproveByManager();
        if (!result) return result;
        core = order.getOrderInStock();
        CarPurchaseOrderInStockCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newOrderEntity);

        if(result){
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.REQUEST, orderMapper.toOrderSentForApprovalOrderInStock(core, OrderInStockEventType.CAR_IN_STOCK_RESERVE));
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие запроса на резервирование машины в наличии на складе сохранено в outbox");
            MDC.clear();
        }

        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean payment(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockInOrderCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);
        boolean result = order.tryPay();
        if (!result) return result;
        core = order.getOrderInStock();
        CarPurchaseOrderInStockCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newOrderEntity);

        if(result){
            EventEntity eventEntity = outboxEventService.saveEvent(EventType.ORDER_IN_STOCK, EventSubtype.REQUEST, orderMapper.toOrderSentForApprovalOrderInStock(core, OrderInStockEventType.READY_FOR_ISSUE));
            MDC.put("event.id", eventEntity.getId().toString());
            log.info("событие запроса на готовность машины в наличии к выдаче на складе сохранено в outbox");
            MDC.clear();
        }

        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public boolean complete(UUID orderID){
        CarPurchaseOrderInStockCoreEntity orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockInOrderCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);
        boolean result = order.tryComplete();
        if (!result) return result;
        core = order.getOrderInStock();
        CarPurchaseOrderInStockCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newOrderEntity);
        return result;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public boolean cancel(UUID orderID){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        CarPurchaseOrderInStockCoreEntity orderEntity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")))
        {
            orderEntity = carPurchaseOrderInStockRepository.findByIdAndClientId(orderID, UUID.fromString(jwt.getSubject()))
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }else{
            orderEntity = carPurchaseOrderInStockRepository.findById(orderID)
                    .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        }
        CarPurchaseOrderInStockInOrderCore core = orderMapper.toDomain(orderEntity);
        CarPurchaseOrderInStockInOrder order = new CarPurchaseOrderInStockInOrder(core);
        boolean result = order.tryCancel();
        if (!result) return result;
        core = order.getOrderInStock();
        CarPurchaseOrderInStockCoreEntity newOrderEntity = orderMapper.toEntity(core);
        newOrderEntity.setCreatedAt(orderEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newOrderEntity);
        return result;
    }

    @RabbitListener(queues = RabbitConfig.ORDER_IN_STOCK_RESPONSE_QUEUE)
    public void rabbitListener(String json){
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с ответами на заявки на одобрение заказов на машины в наличии");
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
                case "APPROVE"->{
                    OrderInStockApprovedEvent orderInStockApprovedEvent = objectMapper.readValue(event.getPayload(), OrderInStockApprovedEvent.class);
                    approve(orderInStockApprovedEvent);
                }
                case "REJECT"->{
                    OrderInStockRejectedEvent orderInStockRejectedEvent = objectMapper.readValue(event.getPayload(), OrderInStockRejectedEvent.class);
                    reject(orderInStockRejectedEvent);
                }
                default -> throw new MyMessageException("Такого подтипа событий с ответами на заявки на одобрение заказов на машины в наличии не предусмотрено");

            }
        }catch (JsonProcessingException jsonException){
            log.error("событие, полученное из очереди  с ответами на заявки на одобрение заказов на машины в наличии не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь с ответами на заявки на одобрение заказов на машины в наличии не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        }
        finally {
            MDC.clear();
        }

    }

    private void approve(OrderInStockApprovedEvent orderInStockApprovedEvent){
        CarPurchaseOrderInStockCoreEntity orderCoreEntity = carPurchaseOrderInStockRepository.findById(orderInStockApprovedEvent.getSourceOrderId())
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockInOrderCore orderCore = orderMapper.toDomain(orderCoreEntity);
        CarPurchaseOrderInStockInOrder orderInStock = new CarPurchaseOrderInStockInOrder(orderCore);

        switch (orderInStockApprovedEvent.getOrderInStockEventType()){
            case OrderInStockEventType.CAR_IN_STOCK_RESERVE -> {
                orderInStock.tryAwaitPayment();
            }
            case OrderInStockEventType.READY_FOR_ISSUE -> {
                orderInStock.tryReadyForIssue();
            }
            default -> throw new MyMessageException("Такого подтипа заявки на одобрение на заказ на машину в наличии не предусмотрено");
        }
        CarPurchaseOrderInStockCoreEntity newEntity = orderMapper.toEntity(orderInStock.getOrderInStock());
        newEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newEntity);
    }

    private void reject(OrderInStockRejectedEvent orderInStockRejectedEvent){

        CarPurchaseOrderInStockCoreEntity orderCoreEntity = carPurchaseOrderInStockRepository.findById(orderInStockRejectedEvent.getSourceOrderId())
                .orElseThrow(()->new EntityNotFoundException("заказа на машину в наличию по данному айди не найдено"));
        CarPurchaseOrderInStockInOrderCore orderCore = orderMapper.toDomain(orderCoreEntity);
        CarPurchaseOrderInStockInOrder orderInStock = new CarPurchaseOrderInStockInOrder(orderCore);
        orderInStock.tryCancel();
        CarPurchaseOrderInStockCoreEntity newEntity = orderMapper.toEntity(orderInStock.getOrderInStock());
        newEntity.setCreatedAt(orderCoreEntity.getCreatedAt());
        carPurchaseOrderInStockRepository.save(newEntity);

    }


}
