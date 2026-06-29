package ru.tkachenko.businesslogic.messaging.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tkachenko.businesslogic.messaging.events.Event;
import ru.tkachenko.businesslogic.messaging.events.EventSubtype;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.event.EventStatus;
import ru.tkachenko.dataaccess.repositories.events.EventInWarehouseJpaRepository;
import ru.tkachenko.mapper.MyMappingException;

import java.util.List;

@Transactional
@Service
public class OutboxEventService {

    private EventInWarehouseJpaRepository eventRepository;
    private ObjectMapper objectMapper;
    private Integer limit = 10;

    @Autowired
    public OutboxEventService(EventInWarehouseJpaRepository eventRepository, ObjectMapper objectMapper){
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    public EventEntity saveEvent(EventType type, EventSubtype subtype, Event event){
        try{
            String json = objectMapper.writeValueAsString(event);
            EventEntity eventEntity = EventEntity
                    .builder()
                    .type(type)
                    .subtype(subtype)
                    .payload(json)
                    .status(EventStatus.CREATED)
                    .removed(false)
                    .build();

            return eventRepository.saveAndFlush(eventEntity);
        } catch (JsonProcessingException e) {
            throw new MyMappingException("неудача преобразования события в json: "+e.getMessage());
        }
    }

    public List<EventEntity> getCreatedEvents(EventStatus status){
        List<EventEntity> eventEntities = eventRepository.findEventsForPublish(status, PageRequest.of(0, limit));
        for (EventEntity e : eventEntities){
            e.setStatus(EventStatus.IN_PROCESS);
        }
        eventRepository.flush();
        return eventEntities;
    }

    public void markAsPublished(EventEntity eventEntity){
        eventEntity.setStatus(EventStatus.PUBLISHED);
        eventRepository.save(eventEntity);
    }

    public void markAsFailed(EventEntity eventEntity){
        eventEntity.setStatus(EventStatus.FAILED);
        eventRepository.save(eventEntity);
    }

}
