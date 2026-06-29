package ru.tkachenko.businesslogic.messaging.events.carsinstock;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class CarInStockDeleteEvent extends Event {
    private UUID id;
}
