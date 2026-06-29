package ru.tkachenko.businesslogic.messaging.events.details;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class DetailDeleteEvent extends Event {
    private UUID id;
}
