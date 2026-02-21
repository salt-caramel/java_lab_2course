package ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class CarPurchaseOrderInStockInMemoryRepository implements CarPurchaseOrderInStockRepository {

    private HashMap<UUID, CarPurchaseOrderInStock> repository;

    @Override
    public void add(CarPurchaseOrderInStock order) {
        repository.put(order.getOrderInStockId(), order);
    }

    @Override
    public CarPurchaseOrderInStock getById(UUID orderId) {
        return repository.get(orderId);
    }

    @Override
    public void deleteById(UUID orderId) {
        repository.remove(orderId);
    }

    @Override
    public Collection<CarPurchaseOrderInStock> getValues() {
        return repository.values();
    }
}
