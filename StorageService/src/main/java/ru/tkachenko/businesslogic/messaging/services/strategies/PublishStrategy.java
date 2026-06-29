package ru.tkachenko.businesslogic.messaging.services.strategies;

import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.dataaccess.entities.event.EventEntity;

public interface PublishStrategy {
    void publishEvent(EventEntity eventEntity);
    public EventType type();
}
