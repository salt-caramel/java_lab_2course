package ru.tkachenko.businesslogic.messaging.events.carsinstock;

import lombok.*;
import ru.tkachenko.businesslogic.messaging.events.Event;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarInStockAddEvent extends Event {
    private UUID id;
    private BigDecimal price;
    private String brand;
    private String model;
    private String bodywork;
    private String fuelType;
    private double enginePower;
    private double engineCapacity;
    private String gearShiftBox;
    private String vehicleDrive;
    private String color;
    private UUID baseConfigurationId;
}
