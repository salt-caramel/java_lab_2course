package ru.tkachenko.dto.car;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;

import java.math.BigDecimal;
import java.util.UUID;


@Data
@NoArgsConstructor
public class CarInWarehouseResponseDTO {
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
    private ConfigurationInWarehouseResponseDTO baseConfigurationDto;
    private Integer remains;
    private Integer reserve;
}
