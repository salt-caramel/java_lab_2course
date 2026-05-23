package ru.tkachenko.businesslogic.messaging.events.configurations;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ConfigurationDeleteEvent extends Event {
    private UUID id;
}
