package ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;

import java.util.Collection;
import java.util.UUID;

public interface CarPurchaseOrderInStockRepository {
    void add(CarPurchaseOrderInStock order);
    CarPurchaseOrderInStock getById(UUID orderId);
    void deleteById(UUID orderId);
    Collection<CarPurchaseOrderInStock> getAll();
    void update(CarPurchaseOrderInStock newOrder);

}
