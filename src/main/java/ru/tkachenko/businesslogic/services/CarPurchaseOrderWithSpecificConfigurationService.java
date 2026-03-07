package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.cars.services.CarBuilder;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationCore;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories.CarPurchaseOrderWithSpecificConfigurationRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.carsinordersrepositories.CarInOrdersRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.math.BigDecimal;
import java.util.*;

@AllArgsConstructor
public class CarPurchaseOrderWithSpecificConfigurationService {
    final CarPurchaseOrderWithSpecificConfigurationRepository carPurchaseOrderWithSpecificConfigurationRepository;
    final CarDealershipManagerRepository carDealershipManagerRepository;
    final CarRepository carRepository;
    final CarInOrdersRepository carInOrdersRepository;
    final CarConfigurationRepository carConfigurationRepository;
    final DetailRepository detailRepository;

    public CarPurchaseOrderWithSpecificConfiguration AddCarPurchaseWithSpecificConfiguration(UUID clientId, UUID carId, UUID configurationId) {
        Car carInStock = carRepository.getById(carId);
        if(carInStock.getConfigurationId() == configurationId) throw new DomainValidationException("заявку на автомобиль с кофигурацией нельзя оформлять на автомобиль в наличии");

        CarBuilder carBuilder = new CarBuilder(detailRepository, carConfigurationRepository, carInStock);
        Car newCar = carBuilder.withConfiguration(configurationId).build();
        carInOrdersRepository.add(newCar);

        Collection<CarDealershipManager> managers = carDealershipManagerRepository.getAll();
        Random random = new Random();
        double index = random.nextInt(managers.size());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        UUID managerId = iterator.next().getManagerId();

        Price price = new Price(BigDecimal.valueOf(0));
        price = price.add(newCar.getPrice());
        for (var detail : carConfigurationRepository.getById(newCar.getConfigurationId()).getDetails().values()){
            price = price.add(detailRepository.getById(detail).getPrice());
        }

        var order = new CarPurchaseOrderWithSpecificConfiguration(new CarPurchaseOrderWithSpecificConfigurationCore(clientId, newCar.getCarID(), managerId, price));
        carPurchaseOrderWithSpecificConfigurationRepository.add(order);
        return order;
    }

    public CarPurchaseOrderWithSpecificConfiguration getCarPurchaseOrderWithSpecificConfiguration(UUID orderId){
        return carPurchaseOrderWithSpecificConfigurationRepository.getById(orderId);
    }
}
