package ru.tkachenko.businesslogic.messaging.services;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.businesslogic.messaging.services.strategies.PublishStrategy;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.entities.event.EventStatus;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EventScheduler {

    private final OutboxEventService outboxEventService;
    private final Map<EventType, PublishStrategy> strategyMap;

    @Autowired
    public EventScheduler(OutboxEventService outboxEventService, List<PublishStrategy> strategies){
        this.outboxEventService = outboxEventService;
        this.strategyMap = strategies.stream().collect(Collectors.toMap(
                PublishStrategy::type,
                s->s
        ));
    }

    @Scheduled(fixedRate = 5000, initialDelay = 10000)
    @Transactional
    public void publishEvents(){
        List<EventEntity> eventEntities = outboxEventService.getCreatedEvents(EventStatus.CREATED);
        if (eventEntities.isEmpty()) return;
        log.info("шедулер начинает работу");
        for (EventEntity event : eventEntities){
            MDC.put("event.id", event.getId().toString());
            try {
                PublishStrategy strategy = strategyMap.get(event.getType());
                strategy.publishEvent(event);
                outboxEventService.markAsPublished(event);
                log.info("событие отправлено в очередь");
            }catch (Exception e){
                outboxEventService.markAsFailed(event);
                log.error("событие не отправлено в очередь");
                throw new MyMessageException(e.getMessage());
            }finally {
                MDC.clear();
            }
        }
    }
}
