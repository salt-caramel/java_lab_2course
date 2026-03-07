package ru.tkachenko.businesslogic.domain.cars.entitites;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.UUID;

@Getter
public class Car implements Cloneable{

    private UUID carID;
    @Setter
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

    private UUID baseConfigurationId;
    private UUID configurationId;

    public Car(Price price, String brand, String model, String bodywork, String fuelType, EnginePower enginePower,
               EngineCapacity engineCapacity, String gearShiftBox, String vehicleDrive, String color, UUID baseConfigurationId, UUID configurationId)  throws DomainValidationException {
        if (!price.isPositiveOrZero()) throw new DomainValidationException("цена должна быть положительным числом");
        carID = UUID.randomUUID();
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
        this.baseConfigurationId = baseConfigurationId;
        this.configurationId = configurationId;
    }

    private Car(){}

    @Override
    public Car clone(){
        Car cloned = new Car();
        cloned.carID = UUID.randomUUID();
        cloned.price = price.clone();
        cloned.brand = brand;
        cloned.model = model;
        cloned.bodywork = bodywork;
        cloned.fuelType = fuelType;
        cloned.enginePower = enginePower.clone();
        cloned.engineCapacity = engineCapacity.clone();
        cloned.gearShiftBox = gearShiftBox;
        cloned.vehicleDrive = vehicleDrive;
        cloned.color = color;
        cloned.baseConfigurationId = baseConfigurationId;
        cloned.configurationId = configurationId;
        return cloned;
    }

}
