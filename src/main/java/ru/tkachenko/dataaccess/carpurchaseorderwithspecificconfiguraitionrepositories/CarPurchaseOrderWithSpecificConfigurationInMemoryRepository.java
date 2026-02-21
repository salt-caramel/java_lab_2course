package ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;

import java.util.HashMap;
import java.util.UUID;

public class CarPurchaseOrderWithSpecificConfigurationInMemoryRepository implements CarPurchaseOrderWithSpecificConfigurationRepository {

    private HashMap<UUID, CarPurchaseOrderWithSpecificConfiguration> repository;

    @Override
    public CarPurchaseOrderWithSpecificConfiguration add(CarPurchaseOrderWithSpecificConfiguration carOrder) {
        repository.put(carOrder.getOrderWithSpecificConfigurationId(), carOrder);
        return  carOrder;
    }
}
