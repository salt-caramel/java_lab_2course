package ru.tkachenko.dto.car;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import ru.tkachenko.dto.configuration.ConfigurationRequestDTO;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Getter
public class CarRequestDTO {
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
    private UUID configurationId;
}
