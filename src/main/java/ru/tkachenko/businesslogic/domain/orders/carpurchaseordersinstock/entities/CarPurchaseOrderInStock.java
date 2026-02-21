package ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.entities;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.businesslogic.domain.orders.carpurchaseordersinstock.models.CarPurchaseOrderInStockStatus;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;

import java.util.Collection;
import java.util.Iterator;
import java.util.Random;
import java.util.UUID;

public class CarPurchaseOrderInStock {
    @Getter
    private UUID orderInStockId;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    @Getter
    private CarPurchaseOrderInStockStatus status;

    public CarPurchaseOrderInStock(UUID clientId, UUID carId, UUID carDealershipManager){
        this.clientId = clientId;
        this.carId = carId;
        status = CarPurchaseOrderInStockStatus.PLACED;
        orderInStockId = UUID.randomUUID();
        managerId = carDealershipManager;
    }

}
