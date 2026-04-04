package ru.tkachenko.dto.car;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class CarResponseDTO {
    private UUID id;
    @Setter
    private BigDecimal price;
    private String brand;
    private String model;
    private String bodywork;
    private String fuelType;
    @Setter
    private double enginePower;
    @Setter
    private double engineCapacity;
    private String gearShiftBox;
    private String vehicleDrive;
    private String color;
    @Setter
    private ConfigurationResponseDTO baseConfigurationDto;
    @Setter
    private ConfigurationResponseDTO configurationDto;
}
