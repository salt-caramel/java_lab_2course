package ru.tkachenko.businesslogic.messaging.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.repositories.consumeevents.ConsumeEventsInOrderJpaRepository;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class EventConsumerService {
    final private ConsumeEventsInOrderJpaRepository consumeEventsInOrderJpaRepository;

    public EventConsumerService(ConsumeEventsInOrderJpaRepository consumeEventsInOrderJpaRepository){
        this.consumeEventsInOrderJpaRepository = consumeEventsInOrderJpaRepository;
    }

    public Boolean eventIsExists(UUID id){
        return consumeEventsInOrderJpaRepository.existsById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registerEvent(UUID id){
        ConsumeEventEntity consumeEventEntity = ConsumeEventEntity
                .builder()
                .id(id)
                .status(ConsumeEventStatus.CREATED)
                .removed(false)
                .processedAt(Instant.now())
                .build();

        consumeEventsInOrderJpaRepository.save(consumeEventEntity);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void changeEventStatus(UUID id, ConsumeEventStatus consumeEventStatus){
        ConsumeEventEntity consumeEventEntity = consumeEventsInOrderJpaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("нет события с таким айди"));
        consumeEventEntity.setStatus(consumeEventStatus);
        consumeEventsInOrderJpaRepository.save(consumeEventEntity);
    }
}
