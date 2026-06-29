package ru.tkachenko.businesslogic.domain.car.entitites;

import lombok.*;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.IncompatibleComponentException;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class CarInOrder {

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
    private ConfigurationInOrder baseConfiguration;
    @NonNull
    private ConfigurationInOrder configuration;

    @Builder
    public CarInOrder(UUID id, @NonNull Price price, String brand, String model, String bodywork, String fuelType, EnginePower enginePower,
                      EngineCapacity engineCapacity, String gearShiftBox, String vehicleDrive, String color, @NonNull ConfigurationInOrder otherBaseConfiguration, @NonNull ConfigurationInOrder otherConfiguration) {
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

        checkConfiguration(otherBaseConfiguration);
        this.baseConfiguration = otherBaseConfiguration;

        if(!(baseConfiguration.getId() == otherConfiguration.getId())) {

            checkConfiguration(otherConfiguration);

            if (otherConfiguration.getDetails().size() > baseConfiguration.getDetails().size()){
                throw new DomainValidationException("Данная конфигурация имеет детали, которые не поддерживает данная машина");
            }
            for(var type : baseConfiguration.getDetails().keySet()){
                if (!otherConfiguration.getDetails().containsKey(type)){
                    throw new DomainValidationException("отсутсвует обязательный узел " + type);
                }
            }
        }
        this.configuration = otherConfiguration;
    }

    private void checkConfiguration(ConfigurationInOrder configuration){
        if(brand == null || model == null){throw new DomainValidationException("без знания бренда или модели автомобиля нельзя назначить конфигурацию");}
        HashMap<Class<? extends DetailInOrder>, DetailInOrder> details = configuration.getDetails();
        for(Map.Entry<Class<? extends DetailInOrder>, DetailInOrder> pair: details.entrySet()){
            DetailInOrder detail = pair.getValue();
            if(!detail.getSupportedModels().containsKey(brand)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с брендом " + brand);
            }
            if(!detail.getSupportedModels().get(brand).contains(model)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с моделью " + brand + " " + model);
            }
        }
    }

}
