package ru.tkachenko.dataaccess.carpurchaseorderwithspecificconfiguraitionrepositories;

import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities.CarPurchaseOrderInStock;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities.CarPurchaseOrderWithSpecificConfiguration;

import java.util.Collection;
import java.util.UUID;

public interface CarPurchaseOrderWithSpecificConfigurationRepository {
    void add(CarPurchaseOrderWithSpecificConfiguration carOrder);
    CarPurchaseOrderWithSpecificConfiguration getById(UUID orderId);
    void deleteById(UUID orderId);
    Collection<CarPurchaseOrderWithSpecificConfiguration> getValues();
}
