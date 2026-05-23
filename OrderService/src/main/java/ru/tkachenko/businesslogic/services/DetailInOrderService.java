package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.details.DetailAddEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailEditEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.details.DetailInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.detail.DetailOrderJpaRepository;
import ru.tkachenko.mapper.detail.DetailInOrderMapper;

import java.util.UUID;

@Service
@Slf4j
@Transactional
public class DetailInOrderService {
    final private DetailOrderJpaRepository repository;
    final private DetailInOrderMapper mapper;
    final private EventConsumerService eventConsumerService;

    final private ObjectMapper objectMapper;

    @Autowired
    public DetailInOrderService(DetailOrderJpaRepository repository,
                                DetailInOrderMapper mapper,
                                ObjectMapper objectMapper,
                                EventConsumerService eventConsumerService){
        this.repository = repository;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
        this.eventConsumerService = eventConsumerService;
    }


    @RabbitListener(queues = RabbitConfig.DETAIL_QUEUE)
    public void rabbitListener(String json){
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с деталями");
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
                    DetailAddEvent addEvent = objectMapper.readValue(event.getPayload(), DetailAddEvent.class);
                    add(addEvent, eventIdAsString);
                }
                case "DELETE" -> {
                    DetailDeleteEvent deleteEvent = objectMapper.readValue(event.getPayload(), DetailDeleteEvent.class);
                    delete(deleteEvent, eventIdAsString);
                }
                case "EDIT" ->{
                    DetailEditEvent editEvent = objectMapper.readValue(event.getPayload(), DetailEditEvent.class);
                    edit(editEvent, eventIdAsString);
                }
                default -> throw new MyMessageException("Такого подтипа событий деталей не предусмотрено");
            }
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.SUCCESS);

        }catch (JsonProcessingException jsonException){
            log.error("событие, полученное в очереди деталей не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь деталей не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        }
        finally {
            MDC.clear();
        }

    }

    private void add(DetailAddEvent detailAddEvent, String eventId){
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события добавления детали");
            DetailInOrder detailInOrder = mapper.toDomain(detailAddEvent);
            DetailInOrderEntity entity = mapper.toEntity(detailInOrder);
            repository.save(entity);
            log.info("событие добавления детали обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события добавления детали произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }

    }

    private void delete(DetailDeleteEvent detailDeleteEvent, String eventId){
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события удаление детали");
            repository.deleteById(detailDeleteEvent.getId());
            log.info("событие удаления детали обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события удаления детали произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

    private void edit(DetailEditEvent detailEditEvent, String eventId){

        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события изменения детали");
            DetailInOrderEntity oldEntity = repository.findById(detailEditEvent.getId()).orElseThrow(() -> new EntityNotFoundException("нет детали с таким айди"));
            DetailInOrder detailInOrder = mapper.toDomain(detailEditEvent);
            DetailInOrderEntity newEntity = mapper.toEntity(detailInOrder);
            newEntity.setCreatedAt(oldEntity.getCreatedAt());
            repository.save(newEntity);
            log.info("событие изменения детали обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события изменения детали произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

}
