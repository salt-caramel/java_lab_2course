package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.cars.services.CarBuilder;
import ru.tkachenko.businesslogic.services.carfilters.entities.*;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLink;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class CarService {

    final CarRepository carRepository;
    DetailRepository detailRepository;
    CarConfigurationRepository carConfigurationRepository;

    public CarService(CarRepository carRepository, DetailRepository detailRepository, CarConfigurationRepository carConfigurationRepository){
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.carConfigurationRepository = carConfigurationRepository;
    }

    public Car viewCar(UUID carId){
        return carRepository.getById(carId);
    }

    public Collection<Car> viewCars(){
        return carRepository.getAll();
    }

    public List<Car> filterCars(CarSettings settingName, ArrayList<String> parameters, List<Car> cars, boolean hasBrand){

        FilterContext context = new FilterContext(settingName, parameters, cars, hasBrand);

        FilterNodeLink chain = new FilterPriceFromNode()
                .addNext(new FilterPriceUpToNode())
                .addNext(new FilterBrandNode())
                .addNext(new FilterModelNode())
                .addNext(new FilterBodyworkNode())
                .addNext(new FilterFuelTypeNode())
                .addNext(new FilterEnginePowerNode())
                .addNext(new FilterEngineCapacityNode())
                .addNext(new FilterGearShiftBoxNode())
                .addNext(new FilterVehicleDriveNode())
                .addNext(new FilterColoNode());

        return chain.apply(context);
    }

    public Car addCar(String price, String brand, String model, String bodywork, String fuelType,
                      double enginePower, double engineCapacity, String gearShiftBox,
                      String vehicleDrive, String color, UUID baseConfigurationId, UUID configurationId){
        Car car = new CarBuilder(detailRepository, carConfigurationRepository)
                        .withPrice(new Price(new BigDecimal(price)))
                        .withBrand(brand)
                        .withModel(model)
                        .withBodywork(bodywork)
                        .withFuelType(fuelType)
                        .withEnginePower(new EnginePower(enginePower))
                        .withEnginCapacity(new EngineCapacity(engineCapacity))
                        .withGearShiftBox(gearShiftBox)
                        .withVehicleDrive(vehicleDrive)
                        .withColor(color)
                        .withBaseConfiguration(baseConfigurationId)
                        .withConfiguration(configurationId)
                        .build();
        carRepository.add(car);
        return car;
    }

}
