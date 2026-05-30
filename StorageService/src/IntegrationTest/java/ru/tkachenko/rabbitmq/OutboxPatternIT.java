package ru.tkachenko.rabbitmq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.details.DetailAddEvent;
import ru.tkachenko.businesslogic.messaging.services.EventScheduler;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.event.EventStatus;
import ru.tkachenko.dataaccess.repositories.events.EventInWarehouseJpaRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("integrationTest")
public class OutboxPatternIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:management")
            .withAdminUser("admin")
            .withAdminPassword("123");

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry){
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", () -> "admin");
        registry.add("spring.rabbitmq.password", () -> "123");
    }

    @Autowired
    private OutboxEventService outboxEventService;

    @Autowired
    private EventScheduler eventScheduler;

    @Autowired
    private EventInWarehouseJpaRepository eventRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void init(){
        eventRepository.deleteAll();
        rabbitAdmin.purgeQueue(RabbitConfig.DETAIL_QUEUE, false);
    }

    @Test
    void shouldCreateEvent(){
        UUID id = UUID.randomUUID();
        DetailAddEvent detailAddEvent = DetailAddEvent
                .builder()
                .id(id)
                .build();

        EventEntity savedEntity = outboxEventService.saveEvent(
                EventType.DETAIL,
                EventSubtype.ADD,
                detailAddEvent
        );

        EventEntity eventEntity = eventRepository.findById(savedEntity.getId()).orElse(null);

        assertEquals(EventType.DETAIL, eventEntity.getType());
        assertEquals(EventSubtype.ADD, eventEntity.getSubtype());
        assertEquals(EventStatus.CREATED, eventEntity.getStatus());
    }

    @Test
    void shouldPublishEvent(){
        UUID id = UUID.randomUUID();
        DetailAddEvent detailAddEvent = DetailAddEvent
                .builder()
                .id(id)
                .build();

        EventEntity savedEntity = outboxEventService.saveEvent(
                EventType.DETAIL,
                EventSubtype.ADD,
                detailAddEvent
        );

        eventScheduler.publishEvents();

        EventEntity eventEntity = eventRepository.findById(savedEntity.getId()).orElse(null);

        assertEquals(EventType.DETAIL, eventEntity.getType());
        assertEquals(EventSubtype.ADD, eventEntity.getSubtype());
        assertEquals(EventStatus.PUBLISHED, eventEntity.getStatus());

    }

    @Test
    void shouldPostAndGetEvent(){
        UUID id = UUID.randomUUID();
        DetailAddEvent detailAddEvent = DetailAddEvent
                .builder()
                .id(id)
                .build();

        EventEntity savedEntity = outboxEventService.saveEvent(
                EventType.DETAIL,
                EventSubtype.ADD,
                detailAddEvent
        );

        eventScheduler.publishEvents();

        Object message = rabbitTemplate.receiveAndConvert(RabbitConfig.DETAIL_QUEUE);
        assertInstanceOf(EventEntity.class, message);
        EventEntity receivedEventEntity = (EventEntity) message;
        assertEquals(savedEntity.getId(), receivedEventEntity.getId());
        assertEquals(EventType.DETAIL, receivedEventEntity.getType());
        assertEquals(EventSubtype.ADD, receivedEventEntity.getSubtype());
        assertTrue(receivedEventEntity.getPayload().contains(detailAddEvent.getId().toString()));

    }

}
