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
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInWarehouseBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationEditEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.messaging.services.OutboxEventService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.details.DetailInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.detail.DetailInWarehouseJpaRepository;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;
import ru.tkachenko.mapper.detail.DetailInWarehouseMapper;

import java.util.UUID;


@Transactional
@Service
@Slf4j
public class ConfigurationInWarehouseService {
    final private ConfigurationInWarehouseJpaRepository carConfigurationRepository;
    final private DetailInWarehouseJpaRepository detailRepository;
    final private OutboxEventService outboxEventService;
    final private EventConsumerService eventConsumerService;

    final private ConfigurationInWarehouseMapper configurationInWarehouseMapper;
    final private DetailInWarehouseMapper detailMapper;

    final private ObjectMapper objectMapper;


    @Autowired
    public ConfigurationInWarehouseService(ConfigurationInWarehouseJpaRepository configurationJpaRepository,
                                           DetailInWarehouseJpaRepository detailRepository,
                                           ConfigurationInWarehouseMapper configurationInWarehouseMapper,
                                           DetailInWarehouseMapper detailMapper,
                                           OutboxEventService outboxEventService,
                                           ObjectMapper objectMapper,
                                           EventConsumerService eventConsumerService){
        this.carConfigurationRepository = configurationJpaRepository;
        this.detailRepository = detailRepository;
        this.configurationInWarehouseMapper = configurationInWarehouseMapper;
        this.detailMapper = detailMapper;
        this.outboxEventService = outboxEventService;
        this.objectMapper = objectMapper;
        this.eventConsumerService = eventConsumerService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ConfigurationInWarehouseResponseDTO save(ConfigurationInWarehouseRequestDTO requestDTO){
        ConfigurationInWarehouseBuilder builder = new ConfigurationInWarehouseBuilder();
        for(UUID detailId: requestDTO.getDetails()){
            DetailInWarehouseEntity entity = detailRepository.findById(detailId)
                    .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
            DetailInWarehouse detail = detailMapper.toDomain(entity);
            builder.withDetail(detail);
        }
        builder.withId(UUID.randomUUID());
        ConfigurationInWarehouse configuration = builder.build();
        ConfigurationInWarehouseEntity configurationInWarehouseEntity = configurationInWarehouseMapper.toEntity(configuration);
        configurationInWarehouseEntity = carConfigurationRepository.save(configurationInWarehouseEntity);
        configuration = configurationInWarehouseMapper.toDomain(configurationInWarehouseEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CONFIGURATION, EventSubtype.ADD, configurationInWarehouseMapper.toAddEvent(configuration));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие создания конфигурации на складе сохранено в outbox");
        MDC.clear();

        return configurationInWarehouseMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ConfigurationInWarehouseResponseDTO addDetailsToConfiguration(ConfigurationInWarehouseRequestDTO requestDTO){
        ConfigurationInWarehouseEntity oldConfigurationInWarehouseEntity = carConfigurationRepository.findById(requestDTO.getId())
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        ConfigurationInWarehouse configuration = configurationInWarehouseMapper.toDomain(oldConfigurationInWarehouseEntity);
        for (UUID detailId : requestDTO.getDetails()){
            DetailInWarehouseEntity entity = detailRepository.findById(detailId)
                    .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
            DetailInWarehouse detail = detailMapper.toDomain(entity);
            configuration.addDetail(detail);
        }
        ConfigurationInWarehouseEntity newConfigurationInWarehouseEntity = configurationInWarehouseMapper.toEntity(configuration);
        newConfigurationInWarehouseEntity = carConfigurationRepository.save(newConfigurationInWarehouseEntity);
        configuration = configurationInWarehouseMapper.toDomain(newConfigurationInWarehouseEntity);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CONFIGURATION, EventSubtype.EDIT, configurationInWarehouseMapper.toEditEvent(configuration));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие изменения конфигурации на складе сохранено в outbox");
        MDC.clear();

        return configurationInWarehouseMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ConfigurationInWarehouseResponseDTO getByID(UUID configurationID){
        ConfigurationInWarehouseEntity configurationInWarehouseEntity = carConfigurationRepository.findById(configurationID)
                .orElseThrow(()->new EntityNotFoundException("конфигурации с таким айди не найдено"));
        ConfigurationInWarehouse configuration = configurationInWarehouseMapper.toDomain(configurationInWarehouseEntity);
        return configurationInWarehouseMapper.toResponse(configuration);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public void deleteConfiguration(UUID id){
        carConfigurationRepository.deleteById(id);

        EventEntity eventEntity = outboxEventService.saveEvent(EventType.CONFIGURATION, EventSubtype.DELETE, configurationInWarehouseMapper.toDeleteEvent(id));
        MDC.put("event.id", eventEntity.getId().toString());
        log.info("событие удаления конфигурации на складе сохранено в outbox");
        MDC.clear();

    }

    @RabbitListener(queues = RabbitConfig.CONFIGURATION_ORDER_PRODUCE_QUEUE)
    public void rabbitListener(String json) {
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с конфигурациями");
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
                case "ADD" -> {
                    ConfigurationAddEvent addEvent = objectMapper.readValue(event.getPayload(), ConfigurationAddEvent.class);
                    add(addEvent, eventIdAsString);
                }
                case "EDIT" -> {
                    ConfigurationEditEvent editEvent = objectMapper.readValue(event.getPayload(), ConfigurationEditEvent.class);
                    edit(editEvent, eventIdAsString);
                }
                default -> throw new MyMessageException("Такого подтипа событий конфигураций не предусмотрено");
            }
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.SUCCESS);

        } catch (JsonProcessingException jsonException) {
            log.error("событие, полученное в очереди конфигураций не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь конфигураций не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        } finally {
            MDC.clear();
        }
    }

    private void add(ConfigurationAddEvent configurationAddEvent, String eventId){
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события добавления конфигурации");
            ConfigurationInWarehouseBuilder builder = new ConfigurationInWarehouseBuilder();
            for (UUID detailId: configurationAddEvent.getDetails()){
                DetailInWarehouseEntity entity = detailRepository.findById(detailId)
                        .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
                DetailInWarehouse detail = detailMapper.toDomain(entity);
                builder.withDetail(detail);
            }
            builder.withId(configurationAddEvent.getId());
            ConfigurationInWarehouse configurationInOrder = builder.build();
            ConfigurationInWarehouseEntity entity = configurationInWarehouseMapper.toEntity(configurationInOrder);

            carConfigurationRepository.save(entity);
            log.info("событие добавления конфигурации обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события добавления конфигурации произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

    private void edit(ConfigurationEditEvent configurationEditEvent, String eventId) {
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события изменения конфигурации");
            ConfigurationInWarehouseEntity oldEntity = carConfigurationRepository.findById(configurationEditEvent.getId())
                    .orElseThrow(() -> new EntityNotFoundException("нет конфигурации с таким айди"));
            ConfigurationInWarehouse configurationInOrder = configurationInWarehouseMapper.toDomain(oldEntity);
            for (UUID detailId: configurationEditEvent.getDetails()){
                DetailInWarehouseEntity entity = detailRepository.findById(detailId)
                        .orElseThrow(()->new EntityNotFoundException("детали с таким айди не найдено"));
                DetailInWarehouse detail = detailMapper.toDomain(entity);
                configurationInOrder.addDetail(detail);
            }
            ConfigurationInWarehouseEntity newEntity = configurationInWarehouseMapper.toEntity(configurationInOrder);
            newEntity.setCreatedAt(oldEntity.getCreatedAt());
            carConfigurationRepository.save(newEntity);
            log.info("событие изменения детали обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события изменения детали произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

}
