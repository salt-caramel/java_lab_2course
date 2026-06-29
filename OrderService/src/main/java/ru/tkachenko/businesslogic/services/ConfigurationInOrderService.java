package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInOrderBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationEditEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailAddEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailEditEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.dataaccess.entities.details.DetailInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.detail.DetailOrderJpaRepository;
import ru.tkachenko.dto.configuration.ConfigurationInOrderRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;
import ru.tkachenko.mapper.detail.DetailInOrderMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Transactional
@Service
public class ConfigurationInOrderService {
    final private ConfigurationInOrderJpaRepository carConfigurationRepository;
    final private CarInStockInOrderJpaRepository carRepository;
    final private DetailOrderJpaRepository detailRepository;

    final private EventConsumerService eventConsumerService;
    final private OutboxEventService outboxEventService;

    final private CarInOrderMapper carInOrderMapper;
    final private ConfigurationInOrderMapper configurationInOrderMapper;
    final private DetailInOrderMapper detailMapper;

    final private ObjectMapper objectMapper;

    @Autowired
    public ConfigurationInOrderService(ConfigurationInOrderJpaRepository configurationJpaRepository,
                                       CarInStockInOrderJpaRepository carRepository,
                                       DetailOrderJpaRepository detailRepository,
                                       CarInOrderMapper carInOrderMapper,
                                       ConfigurationInOrderMapper configurationInOrderMapper,
                                       DetailInOrderMapper detailMapper,
                                       ObjectMapper objectMapper,
                                       EventConsumerService eventConsumerService,
                                       OutboxEventService outboxEventService){
        this.carConfigurationRepository = configurationJpaRepository;
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.carInOrderMapper = carInOrderMapper;
        this.configurationInOrderMapper = configurationInOrderMapper;
        this.detailMapper = detailMapper;
        this.objectMapper = objectMapper;
        this.eventConsumerService = eventConsumerService;
        this.outboxEventService = outboxEventService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ConfigurationInOrderResponseDTO startConfiguration(UUID carInStockId){
        CarInStockInOrderEntity carInStockInOrderEntity = carRepository.findById(carInStockId)
                .orElseThrow(()-> new EntityNotFoundException("Машины в наличии с таким айди не найдено"));
        CarInOrder carInOrder = carInOrderMapper.toDomain(carInStockInOrderEntity);
        ConfigurationInOrder configuration = carInOrder.getBaseConfiguration();
        ConfigurationInOrder newConfiguration = configuration.clone();
        ConfigurationInOrderEntity configurationInOrderEntity = configurationInOrderMapper.toEntity(newConfiguration);
        configurationInOrderEntity.setCreatedAt(Instant.now());
        configurationInOrderEntity = carConfigurationRepository.save(configurationInOrderEntity);
        newConfiguration = configurationInOrderMapper.toDomain(configurationInOrderEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CONFIGURATION, EventSubtype.ADD, configurationInOrderMapper.toAddEvent(newConfiguration));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие создания конфигурации в заказах сохранено в outbox");
        MDC.clear();

        return configurationInOrderMapper.toResponse(newConfiguration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ConfigurationInOrderResponseDTO addDetailsToConfiguration(ConfigurationInOrderRequestDTO requestDTO){
        ConfigurationInOrderEntity oldConfigurationInOrderEntity = carConfigurationRepository.findById(requestDTO.getId())
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        ConfigurationInOrder configuration = configurationInOrderMapper.toDomain(oldConfigurationInOrderEntity);
        for (UUID detailId : requestDTO.getDetails()){
            DetailInOrderEntity entity = detailRepository.findById(detailId)
                    .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
            DetailInOrder detail = detailMapper.toDomain(entity);
            configuration.addDetailToSpecificConfiguration(detail);
        }
        ConfigurationInOrderEntity newConfigurationInOrderEntity = configurationInOrderMapper.toEntity(configuration);
        newConfigurationInOrderEntity = carConfigurationRepository.save(newConfigurationInOrderEntity);
        configuration = configurationInOrderMapper.toDomain(newConfigurationInOrderEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CONFIGURATION, EventSubtype.EDIT, configurationInOrderMapper.toEditEvent(configuration));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие изменения конфигурации в заказах сохранено в outbox");
        MDC.clear();

        return configurationInOrderMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ConfigurationInOrderResponseDTO getByID(UUID configurationID){
        ConfigurationInOrderEntity configurationInOrderEntity = carConfigurationRepository.findById(configurationID)
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        ConfigurationInOrder configuration = configurationInOrderMapper.toDomain(configurationInOrderEntity);
        return configurationInOrderMapper.toResponse(configuration);
    }


    @RabbitListener(queues = RabbitConfig.CONFIGURATION_STORAGE_PRODUCE_QUEUE)
    public void rabbitListener(String json){
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с конфигурациями");
        try {
            obj = objectMapper.readTree(json);
            subtype = obj.get("subtype").asText();
        }catch (Exception exception){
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
            switch (subtype){
                case "ADD" -> {
                    ConfigurationAddEvent addEvent = objectMapper.readValue(event.getPayload(), ConfigurationAddEvent.class);
                    add(addEvent, eventIdAsString);
                }
                case "DELETE" -> {
                    ConfigurationDeleteEvent deleteEvent = objectMapper.readValue(event.getPayload(), ConfigurationDeleteEvent.class);
                    delete(deleteEvent, eventIdAsString);
                }
                case "EDIT" ->{
                    ConfigurationEditEvent editEvent = objectMapper.readValue(event.getPayload(), ConfigurationEditEvent.class);
                    edit(editEvent, eventIdAsString);
                }
                default -> throw new MyMessageException("Такого подтипа событий конфигураций не предусмотрено");
            }
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.SUCCESS);

        }catch (JsonProcessingException jsonException){
            log.error("событие, полученное в очереди конфигураций не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь конфигураций не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        }
        finally {
            MDC.clear();
        }

    }


    private void add(ConfigurationAddEvent configurationAddEvent, String eventId){
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события добавления конфигурации");
            ConfigurationInOrderBuilder builder = new ConfigurationInOrderBuilder();
            builder.withId(configurationAddEvent.getId());
            for (UUID detailId: configurationAddEvent.getDetails()){
                DetailInOrderEntity entity = detailRepository.findById(detailId)
                        .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
                DetailInOrder detail = detailMapper.toDomain(entity);
                builder.withDetail(detail);
            }

            ConfigurationInOrder configurationInOrder = builder.build();
            ConfigurationInOrderEntity entity = configurationInOrderMapper.toEntity(configurationInOrder);
            entity.setCreatedAt(Instant.now());
            carConfigurationRepository.save(entity);
            log.info("событие добавления конфигурации обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события добавления конфигурации произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

    private void delete(ConfigurationDeleteEvent configurationDeleteEvent, String eventId) {
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события удаления конфигурации");
            carConfigurationRepository.deleteById(configurationDeleteEvent.getId());
            log.info("событие удаления конфигурации обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события удаления конфигурации произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

    private void edit(ConfigurationEditEvent configurationEditEvent, String eventId) {
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события изменения конфигурации");
            ConfigurationInOrderEntity oldEntity = carConfigurationRepository.findById(configurationEditEvent.getId())
                    .orElseThrow(() -> new EntityNotFoundException("нет конфигурации с таким айди"));
            ConfigurationInOrder configurationInOrder = configurationInOrderMapper.toDomain(oldEntity);
            for (UUID detailId: configurationEditEvent.getDetails()){
                DetailInOrderEntity entity = detailRepository.findById(detailId)
                        .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
                DetailInOrder detail = detailMapper.toDomain(entity);
                configurationInOrder.addDetailToBaseConfiguration(detail);
            }
            ConfigurationInOrderEntity newEntity = configurationInOrderMapper.toEntity(configurationInOrder);
            newEntity.setCreatedAt(oldEntity.getCreatedAt());
            carConfigurationRepository.save(newEntity);
            log.info("событие изменения конфигурации обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события изменения конфигурации произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }


}
