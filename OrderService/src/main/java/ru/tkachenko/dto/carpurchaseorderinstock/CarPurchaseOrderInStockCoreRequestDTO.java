package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CarPurchaseOrderInStockCoreRequestDTO {
    private UUID clientId;
    private UUID carId;
}
