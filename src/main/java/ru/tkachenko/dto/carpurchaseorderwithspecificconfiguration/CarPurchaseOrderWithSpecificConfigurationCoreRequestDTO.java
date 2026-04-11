package ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration;

import lombok.Getter;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

import java.util.UUID;

@Getter
public class CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO {
    private UUID id;
    private UUID clientId;
    private UUID carDealershipManagerId;
    private UUID carInStockId;
    private UUID specificConfigurationId;
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
