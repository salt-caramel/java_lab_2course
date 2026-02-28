package ru.tkachenko.businesslogic.domain.cars.services;

import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.IncompatibleComponentException;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CarBuilder {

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
    private UUID configurationId;;

    private DetailRepository detailRepository;
    private CarConfigurationRepository configurationRepository;

    public CarBuilder(DetailRepository detailRepository, CarConfigurationRepository configurationRepository){
        this.detailRepository = detailRepository;
        this.configurationRepository = configurationRepository;
    }

    public CarBuilder(DetailRepository detailRepository, CarConfigurationRepository configurationRepository, Car car){
        this.detailRepository = detailRepository;
        this.configurationRepository = configurationRepository;
        this.price = car.getPrice();
        this.brand = car.getBrand();
        this.model = car.getModel();
        this.bodywork = car.getBodywork();
        this.fuelType = car.getFuelType();
        this.enginePower = car.getEnginePower();
        this.engineCapacity = car.getEngineCapacity();
        this.gearShiftBox = car.getGearShiftBox();
        this.vehicleDrive = car.getVehicleDrive();
        this.color = car.getColor();
        this.baseConfigurationId = car.getBaseConfigurationId();
        this.configurationId = car.getConfigurationId();
    }

    public CarBuilder withPrice(Price price){
        this.price = price;
        return this;
    }

    public CarBuilder withBrand(String brand){
        this.brand = brand;
        return this;
    }

    public CarBuilder withModel(String model){
        this.model = model;
        return this;
    }

    public CarBuilder withBodywork(String bodywork){
        this.bodywork = bodywork;
        return this;
    }

    public CarBuilder withFuelType(String fuelType){
        this.fuelType = fuelType;
        return this;
    }
    public CarBuilder withEnginePower(EnginePower enginePower){
        this.enginePower = enginePower;
        return this;
    }
    public CarBuilder withEnginCapacity(EngineCapacity engineCapacity){
        this.engineCapacity = engineCapacity;
        return this;
    }
    public CarBuilder withGearShiftBox(String gearShiftBox){
        this.gearShiftBox = gearShiftBox;
        return this;
    }
    public CarBuilder withVehicleDrive(String vehicleDrive){
        this.vehicleDrive = vehicleDrive;
        return this;
    }
    public CarBuilder withColor(String color){
        this.color = color;
        return this;
    }


    public CarBuilder withBaseConfiguration(UUID newConfigurationId){
        Configuration configuration = configurationRepository.getById(newConfigurationId);
        if(brand == null || model == null){throw new DomainValidationException("без знания бренда или можели автомобиля нельзя назначить конфигурацию");}
        HashMap<Class<? extends Detail>, UUID> details = configuration.getDetails();
        for(Map.Entry<Class<? extends Detail>, UUID> pair: details.entrySet()){
            Detail detail = detailRepository.getById(pair.getValue());
            if(!detail.getSupportedModels().containsKey(brand)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с брендом " + brand);
            }
            if(!detail.getSupportedModels().get(brand).contains(model)){
                throw new IncompatibleComponentException("деталь " + detail.getVariant() +  " не совместима с моделью " + brand + " " + model);
            }
        }
        this.baseConfigurationId = newConfigurationId;
        return  this;
    }

    public CarBuilder withConfiguration(UUID newConfigurationId){
        Configuration configuration = configurationRepository.getById(newConfigurationId);
        if(baseConfigurationId == null){throw new DomainValidationException("без наличия базовой конфигурации невозможно добавить другую конфигурацию");}
        if(!(baseConfigurationId == newConfigurationId)) {
            if (brand == null || model == null) {
                throw new DomainValidationException("без знания бренда или можели автомобиля нельзя назначить конфигурацию");
            }
            HashMap<Class<? extends Detail>, UUID> details = configuration.getDetails();
            for (Map.Entry<Class<? extends Detail>, UUID> pair : details.entrySet()) {
                Detail detail = detailRepository.getById(pair.getValue());
                if (!detail.getSupportedModels().containsKey(brand)) {
                    throw new IncompatibleComponentException("деталь " + detail.getVariant() + " не совместима с брендом " + brand);
                }
                if (!detail.getSupportedModels().get(brand).contains(model)) {
                    throw new IncompatibleComponentException("деталь " + detail.getVariant() + " не совместима с моделью " + brand + " " + model);
                }
            }
            Configuration baseConfiguration = configurationRepository.getById(baseConfigurationId);
            if (configuration.getDetails().size() > baseConfiguration.getDetails().size()){
                throw new DomainValidationException("Данная конфигурация имеет детали, которые не поддерживает данная машина");
            }
            for(var type : baseConfiguration.getDetails().keySet()){
                if (!configuration.getDetails().containsKey(type)){
                    throw new DomainValidationException("отсутсвует обязательный узел " + type);
                }
            }
        }
        this.configurationId = newConfigurationId;
        return this;
    }

    public Car build(){
        if(price == null){throw new DomainValidationException("у машины должна быть указана цена");}
        if(brand == null){throw new DomainValidationException("у машины должен быть указан бренд");}
        if(model == null){throw new DomainValidationException("у машины должна быть указана модель");}
        if(bodywork == null){throw new DomainValidationException("у машины должен быть указан кузов");}
        if(fuelType == null){throw new DomainValidationException("у машины должен быть указан тип топлива");}
        if(enginePower == null){throw new DomainValidationException("у машины должна быть указана мощность двигателя");}
        if(engineCapacity == null){throw new DomainValidationException("у машины должен быть указан объём двигателя");}
        if(gearShiftBox == null){throw new DomainValidationException("у машины должнен быть указан тип КПП");}
        if(vehicleDrive == null){throw new DomainValidationException("у машины должнен быть указан привод");}
        if(color == null){throw new DomainValidationException("у машины должен быть указан цвет");}
        if(baseConfigurationId == null){throw new DomainValidationException("у машины должна быть указана базовая конфигурация");}
        if(configurationId == null){throw new DomainValidationException("у машины должна быть указана конфигурация");}
        return new Car(price, brand, model, bodywork, fuelType, enginePower, engineCapacity, gearShiftBox, vehicleDrive, color, baseConfigurationId, configurationId);
    }



}
