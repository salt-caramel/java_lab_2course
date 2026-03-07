package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockCore;
import ru.tkachenko.dataaccess.carconfigurationrepositories.CarConfigurationRepository;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;
import ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties.CarPurchaseOrderInStockRepository;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.carsinordersrepositories.CarInOrdersRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Iterator;
import java.util.Random;
import java.util.UUID;

@AllArgsConstructor
public class CarPurchaseOrderInStockService {

    final CarPurchaseOrderInStockRepository carPurchaseOrderInStockRepository;
    final CarDealershipManagerRepository carDealershipManagerRepository;
    final CarRepository carRepository;
    final CarInOrdersRepository carInOrdersRepository;
    final CarConfigurationRepository carConfigurationRepository;
    final DetailRepository detailRepository;

    public CarPurchaseOrderInStock AddCarPurchaseOrderInStock(UUID clientId, UUID carId) {
        Car carInStock = carRepository.getById(carId);
        Collection<CarDealershipManager> managers = carDealershipManagerRepository.getAll();

        Random random = new Random();
        double index = random.nextInt(managers.size());
        Iterator<CarDealershipManager> iterator = managers.iterator();
        for (int i = 0; i < index; ++i) iterator.next();
        UUID managerId = iterator.next().getManagerId();

        Car newCar = carInStock.clone();
        carInOrdersRepository.add(newCar);

        Price price = new Price(BigDecimal.valueOf(0));
        price = price.add(newCar.getPrice());
        for (var detail : carConfigurationRepository.getById(newCar.getConfigurationId()).getDetails().values()){
            price = price.add(detailRepository.getById(detail).getPrice());
        }

        CarPurchaseOrderInStock order = new CarPurchaseOrderInStock(new CarPurchaseOrderInStockCore(clientId, newCar.getCarID(), managerId, price));
        carPurchaseOrderInStockRepository.add(order);
        return order;
    }

    public CarPurchaseOrderInStock getCarPurchaseOrderInStock(UUID orderId){
        return carPurchaseOrderInStockRepository.getById(orderId);
    }

}
