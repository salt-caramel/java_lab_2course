package ru.tkachenko.businesslogic.messaging.services.strategies;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.EventType;
import ru.tkachenko.dataaccess.entities.event.EventEntity;

@Component
public class PublishOrderInStockEventStrategy implements PublishStrategy{

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    public void publishEvent(EventEntity eventEntity) {
        rabbitTemplate.convertAndSend(RabbitConfig.ORDER_EXCHANGE, RabbitConfig.ORDER_IN_STOCK_REQUEST_ROUTING_KEY, eventEntity);
    }

    @Override
    public EventType type() {
        return EventType.ORDER_IN_STOCK;
    }
}
