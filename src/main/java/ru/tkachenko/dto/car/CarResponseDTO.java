package ru.tkachenko.dto.car;

import lombok.*;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;

import java.math.BigDecimal;
import java.util.UUID;


@Data
@NoArgsConstructor
public class CarResponseDTO {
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
    private ConfigurationResponseDTO baseConfigurationDto;
    private ConfigurationResponseDTO configurationDto;
}
