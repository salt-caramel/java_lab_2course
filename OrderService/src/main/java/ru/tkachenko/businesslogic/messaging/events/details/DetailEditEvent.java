package ru.tkachenko.businesslogic.messaging.events.details;

import lombok.Builder;
import lombok.Getter;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter
public class DetailEditEvent extends Event {
    private UUID id;
    private String variant;
    private BigDecimal price;
    private String discriminatorValue;
    private HashMap<String, HashSet<String>> supportedModels;
}
