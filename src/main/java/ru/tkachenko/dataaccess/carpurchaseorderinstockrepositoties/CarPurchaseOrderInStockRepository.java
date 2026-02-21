package ru.tkachenko.dataaccess.carpurchaseorderinstockrepositoties;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;

public interface CarPurchaseOrderInStockRepository {
    void add(CarPurchaseOrderInStock newOrder);
}
