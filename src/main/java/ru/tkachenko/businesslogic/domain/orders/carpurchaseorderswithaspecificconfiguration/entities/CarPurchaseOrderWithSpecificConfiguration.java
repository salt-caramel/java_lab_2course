package ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockStatus;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseorderswithaspecificconfiguration.models.CarPurchaseOrderWithSpecificConfigurationStatus;

import java.util.UUID;
import java.util.stream.Stream;

public class CarPurchaseOrderWithSpecificConfiguration {
    @Getter
    private UUID orderWithSpecificConfigurationId;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;

    @Getter
    private double price;
    @Getter
    private CarPurchaseOrderWithSpecificConfigurationStatus status;

    public CarPurchaseOrderWithSpecificConfiguration(UUID clientId, UUID carId, UUID carDealershipManager, double price) {
        this.clientId = clientId;
        this.carId = carId;
        this.price = price;
        status = CarPurchaseOrderWithSpecificConfigurationStatus.PLACED;
        orderWithSpecificConfigurationId = UUID.randomUUID();
        managerId = carDealershipManager;
    }
}
