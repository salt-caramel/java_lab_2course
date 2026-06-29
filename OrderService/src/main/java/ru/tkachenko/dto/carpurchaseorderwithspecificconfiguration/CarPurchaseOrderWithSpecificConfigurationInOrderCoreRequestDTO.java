package ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration;

import lombok.Getter;

import java.util.UUID;

@Getter
public class CarPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO {
    private UUID clientId;
    private UUID carInStockId;
    private UUID specificConfigurationId;
}
