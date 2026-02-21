package ru.tkachenko.businesslogic.domain.cars.entitites;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.UUID;

public class Car implements Cloneable{

    @Getter
    private UUID carID;
    @Getter
    @Setter
    private double price;
    @Getter
    private String brand;
    @Getter
    private String model;
    @Getter
    private String bodywork;
    @Getter
    private String fuelType;
    @Getter
    private double enginePower;
    @Getter
    private double engineCapacity;
    @Getter
    private String gearShiftBox;
    @Getter
    private String vehicleDrive;
    @Getter
    private String color;

    @Getter
    @Setter
    private UUID configurationId;

    public Car(double price,  String brand, String model, String bodywork, String fuelType, double enginePower,
               double engineCapacity, String gearShiftBox, String vehicleDrive, String color, UUID configurationId) throws DomainValidationException {
        if (price <= 0) throw new DomainValidationException("цена должна быть положительным числом");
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
        this.configurationId = configurationId;
    }

    @Override
    public Car clone() throws CloneNotSupportedException {
        Car cloned = (Car)super.clone();
        cloned.carID = UUID.randomUUID();
        cloned.price = price;
        cloned.brand = brand;
        cloned.model = model;
        cloned.bodywork = bodywork;
        cloned.fuelType = fuelType;
        cloned.enginePower = enginePower;
        cloned.engineCapacity = engineCapacity;
        cloned.gearShiftBox = gearShiftBox;
        cloned.vehicleDrive = vehicleDrive;
        cloned.color = color;
        cloned.configurationId = configurationId;
        return cloned;
    }

}
