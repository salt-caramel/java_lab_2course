package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.CarSettings;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.services.carfilters.entities.*;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterNodeLink;
import ru.tkachenko.businesslogic.services.carfilters.models.InvalidFilterArgumentException;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class CarService {

    private CarRepository carRepository;


    public Car viewCar(UUID carId){
        return carRepository.getCarById(carId);
    }

    public Collection<Car> viewCars(){
        return carRepository.getCars();
    }

    public List<Car> filterCars(CarSettings settingName, ArrayList<String> parameters, List<Car> cars, boolean hasBrand) throws InvalidFilterArgumentException, DomainValidationException {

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

}
