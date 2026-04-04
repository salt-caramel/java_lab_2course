package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.Getter;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

import java.util.UUID;

@Getter
public class CarPurchaseOrderInStockCoreRequestDTO {
    private UUID id;
    private UUID clientId;
    private UUID carDealershipManagerId;
    private UUID carId;
    private OrderInStockStatesEnum stateEnum;
}
