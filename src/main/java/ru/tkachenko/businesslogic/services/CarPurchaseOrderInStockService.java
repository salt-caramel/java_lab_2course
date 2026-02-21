package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;

import java.util.Collection;
import java.util.Iterator;
import java.util.Random;
import java.util.UUID;

public class CarPurchaseOrderInStockService {

    final CarPurchaseOrderInStockRepository carPurchaseOrderInStockRepository;
    final CarDealershipManagerRepository carDealershipManagerRepository;
    final CarRepository carRepository;
    final CarConfigurationRepository carConfigurationRepository;

    public CarPurchaseOrderInStockService(CarPurchaseOrderInStockRepository carPurchaseOrderInStockRepository, CarDealershipManagerRepository carDealershipManagerRepository, CarRepository carRepository, CarConfigurationRepository carConfigurationRepository){
        this.carPurchaseOrderInStockRepository = carPurchaseOrderInStockRepository;
        this.carDealershipManagerRepository = carDealershipManagerRepository;
        this.carRepository = carRepository;
        this.carConfigurationRepository = carConfigurationRepository;
    }

    public CarPurchaseOrderInStock AddCarPurchaseInStock(UUID clientId, UUID carId) throws CloneNotSupportedException, DomainValidationException {
        Car carInStock = carRepository.getCarById(carId);
        Configuration configuration = carConfigurationRepository.getConfigurationById(carInStock.getConfigurationId());
        if(configuration.getInteriorOfTheSalonId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Интерьер салона\"");
        if(configuration.getRudderId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Руль\"");
        if(configuration.getWheelsId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Колёса\"");
        if(configuration.getTransmissionId() == null) throw new DomainValidationException("отсутствует обязательный узел \"Трансмиссия\"");

        Collection<CarDealershipManager> managers = carDealershipManagerRepository.getValues();
        Random random = new Random();
        double index = random.nextInt(managers.size());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        UUID managerId = iterator.next().getManagerId();
        Car newCar = (Car)carInStock.clone();
        carRepository.add(newCar);
        var order = new CarPurchaseOrderInStock(clientId, newCar.getCarID(), managerId);
        carPurchaseOrderInStockRepository.add(order);
        return order;
    }

}
