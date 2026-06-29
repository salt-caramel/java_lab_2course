package ru.tkachenko.rabbitmq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInWarehouseBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.services.*;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderInStockEventType;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderSentForApprovalInStorageOrderInStockEvent;
import ru.tkachenko.businesslogic.messaging.events.orders.OrderSentForApprovalInStorageOrderWithSpecificConfigurationEvent;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.event.EventStatus;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.detail.DetailInWarehouseJpaRepository;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;
import ru.tkachenko.mapper.detail.DetailInWarehouseMapper;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@Testcontainers
@ActiveProfiles("integrationTest")
public class RabbitMqIT {

    
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;

    @Autowired
    private DetailInWarehouseJpaRepository detailRepository;

    @Autowired
    private ConfigurationInWarehouseJpaRepository configurationRepository;

    @Autowired
    private CarInStockInWarehouseJpaRepository carRepository;

    @Autowired
    private CarPurchaseOrderInStockJpaRepository carPurchaseOrderInStockJpaRepository;

    @Autowired
    private CarPurchaseOrderWithSpecificConfigurationJpaRepository carPurchaseOrderWithSpecificConfigurationJpaRepository;

    @Autowired
    private CarInWarehouseMapper carInWarehouseMapper;

    @Autowired
    private DetailInWarehouseMapper detailMapper;

    @Autowired
    private ConfigurationInWarehouseMapper configurationMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private Keycloak keycloak;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void init(){
        configurationRepository.deleteAll();
        carRepository.deleteAll();
        carPurchaseOrderWithSpecificConfigurationJpaRepository.deleteAll();
        carPurchaseOrderInStockJpaRepository.deleteAll();
        rabbitAdmin.purgeQueue(RabbitConfig.CONFIGURATION_ORDER_PRODUCE_QUEUE, false);
        rabbitAdmin.purgeQueue(RabbitConfig.ORDER_IN_STOCK_REQUEST_QUEUE, false);
        rabbitAdmin.purgeQueue(RabbitConfig.ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_QUEUE, false);

    }

    @Test
    void shouldAddConfigurationWithRabbitMQ() throws JsonProcessingException, InterruptedException {
        UUID configurationId = UUID.randomUUID();
        ConfigurationAddEvent addEvent = ConfigurationAddEvent.builder()
                .id(configurationId)
                .details(new ArrayList<>())
                .build();

        String payload = objectMapper.writeValueAsString(addEvent);
        UUID eventId = UUID.randomUUID();

        EventEntity eventEntity = EventEntity
                .builder()
                .id(eventId)
                .type(EventType.CONFIGURATION)
                .subtype(EventSubtype.ADD)
                .payload(payload)
                .status(EventStatus.CREATED)
                .build();

        rabbitTemplate.convertAndSend(RabbitConfig.CONFIGURATION_ORDER_PRODUCE_QUEUE, eventEntity);

        boolean process = false;
        for (int i = 0; i < 50; ++i){
            if (configurationRepository.existsById(configurationId)){
                process = true;
                break;
            }
            Thread.sleep(100);
        }

        assertTrue(process);
        assertTrue(configurationRepository.existsById(configurationId));

    }

    @Test
    void shouldRequestOrderInStockWithRabbitMQ() throws JsonProcessingException, InterruptedException {

        DetailInWarehouse wheels = new DetailInWarehouseBuilder(new WheelsInWarehouseFactory())
                .withVariant("19 M-Sport")
                .withPrice(new Price(new BigDecimal("95000")))
                .withModel("BMW", "320i")
                .withModel("BMW", "330i")
                .build();

        detailRepository.save(detailMapper.toEntity(wheels));

        ConfigurationInWarehouse baseConfiguration = new ConfigurationInWarehouseBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .build();

        configurationRepository.save(configurationMapper.toEntity(baseConfiguration));

        CarInWarehouse carDomain = CarInWarehouse.builder()
                .price(new Price(new BigDecimal("222222")))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("автомат")
                .vehicleDrive("полный")
                .color("чёрный")
                .baseConfiguration(baseConfiguration)
                .remains(5)
                .reserve(0)
                .build();

        CarInStockInWarehouseEntity car = carRepository.save(carInWarehouseMapper.toEntity(carDomain));

        UUID orderId = UUID.randomUUID();
        OrderSentForApprovalInStorageOrderInStockEvent reserveEvent =
                new OrderSentForApprovalInStorageOrderInStockEvent(orderId, car.getId(), OrderInStockEventType.CAR_IN_STOCK_RESERVE);

        String payload = objectMapper.writeValueAsString(reserveEvent);
        UUID eventId = UUID.randomUUID();

        EventEntity eventEntity = EventEntity
                .builder()
                .id(eventId)
                .type(EventType.ORDER_IN_STOCK)
                .subtype(EventSubtype.REQUEST)
                .payload(payload)
                .status(EventStatus.CREATED)
                .build();

        RealmResource realmResource = mock(RealmResource.class);
        RolesResource rolesResource = mock(RolesResource.class);
        RoleResource roleResource = mock(RoleResource.class);

        UserRepresentation user = new UserRepresentation();
        user.setId(UUID.randomUUID().toString());

        when(keycloak.realm("myrealm")).thenReturn(realmResource);
        when(realmResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get("WAREHOUSE_ADMIN")).thenReturn(roleResource);

        when(roleResource.getUserMembers()).thenReturn(List.of(user));


        rabbitTemplate.convertAndSend(RabbitConfig.ORDER_IN_STOCK_REQUEST_QUEUE, eventEntity);

        boolean process = false;
        for (int i = 0; i < 50; ++i){
            if (carPurchaseOrderInStockJpaRepository.existsBySourceOrderId(orderId)){
                process = true;
                break;
            }
            Thread.sleep(100);
        }

        assertTrue(process);
        assertTrue(carPurchaseOrderInStockJpaRepository.existsBySourceOrderId(orderId));
        car = carRepository.findById(car.getId()).orElse(null);
        
        assertEquals(4, car.getRemains());
        
    }

}
