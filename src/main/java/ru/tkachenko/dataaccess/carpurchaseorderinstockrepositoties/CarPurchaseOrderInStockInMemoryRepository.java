package ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;

import java.util.HashMap;
import java.util.UUID;

public class CarPurchaseOrderInStockInMemoryRepository implements CarPurchaseOrderInStockRepository {

    private HashMap<UUID, CarPurchaseOrderInStock> repository;

    @Override
    public void add(CarPurchaseOrderInStock newOrder) {
        repository.put(newOrder.getOrderInStockId(), newOrder);
    }
}
