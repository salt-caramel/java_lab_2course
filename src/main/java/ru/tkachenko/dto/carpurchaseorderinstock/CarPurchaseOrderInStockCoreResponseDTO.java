package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@Builder
public class CarPurchaseOrderInStockCoreResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID carDealershipManagerId;
    private UUID carId;
    private BigDecimal price;
    private OrderInStockStatesEnum stateEnum;
}
