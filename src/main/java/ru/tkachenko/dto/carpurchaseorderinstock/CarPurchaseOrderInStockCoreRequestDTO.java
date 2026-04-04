package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.Builder;
import lombok.Getter;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

import java.util.UUID;

@Getter
@Builder
public class CarPurchaseOrderInStockCoreRequestDTO {
    private UUID id;
    private UUID clientId;
    private UUID carDealershipManagerId;
    private UUID carId;
    private OrderInStockStatesEnum stateEnum;
}
