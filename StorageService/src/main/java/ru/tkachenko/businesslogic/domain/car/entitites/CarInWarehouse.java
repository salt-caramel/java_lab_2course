package ru.tkachenko.businesslogic.domain.car.entitites;

import lombok.*;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class CarInWarehouse {

    @Setter
    private UUID id;
    @NonNull
    private Price price;
    private String brand;
    private String model;
    private String bodywork;
    private String fuelType;
    private EnginePower enginePower;
    private EngineCapacity engineCapacity;
    private String gearShiftBox;
    private String vehicleDrive;
    private String color;
    @NonNull
    private ConfigurationInWarehouse baseConfiguration;
    private Integer remains;
    private Integer reserve = 0;


    @Builder
    public CarInWarehouse(UUID id, @NonNull Price price, String brand, String model, String bodywork, String fuelType, EnginePower enginePower,
                          EngineCapacity engineCapacity, String gearShiftBox, String vehicleDrive, String color, @NonNull ConfigurationInWarehouse baseConfiguration,
                          Integer remains, Integer reserve) {
        if (!price.isPositiveOrZero()) throw new DomainValidationException("цена должна быть положительным числом");
        this.id = id;
        this.price = price;
        this.brand = brand;
        this.model = model;
        this.bodywork = bodywork;
        this.fuelType = fuelType;
        this.enginePower = enginePower;
        this.engineCapacity = engineCapacity;
        this.gearShiftBox = gearShiftBox;
        this.vehicleDrive = vehicleDrive;
        this.color = color;
        this.baseConfiguration = baseConfiguration;
        this.remains = remains;
        this.reserve = reserve;
    }

    public void addRemains(Integer quantity) {
        remains = remains+quantity;
    }
    public Boolean reserveCar(){
        if (remains == 0){
            return false;
        }
        remains = remains - 1;
        reserve = reserve+1;
        return true;
    }
    public Boolean getFromReserve(){
        if (reserve == 0){
            return false;
        }
        reserve = reserve-1;
        return true;
    }
}
