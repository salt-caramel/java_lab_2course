package ru.tkachenko.businesslogic.messaging.events.configurations;

import lombok.*;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.util.ArrayList;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationEditEvent extends Event {
    private UUID id;
    @Setter
    private ArrayList<UUID> details;
}
