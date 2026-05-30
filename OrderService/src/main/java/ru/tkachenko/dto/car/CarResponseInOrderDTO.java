package ru.tkachenko.dto.car;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;

import java.math.BigDecimal;
import java.util.UUID;


@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarResponseInOrderDTO {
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
    private ConfigurationInOrderResponseDTO baseConfigurationDto;
    private ConfigurationInOrderResponseDTO configurationDto;
}
