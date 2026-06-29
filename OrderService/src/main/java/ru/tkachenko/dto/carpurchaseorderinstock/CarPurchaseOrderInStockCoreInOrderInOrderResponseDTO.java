package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.*;
import ru.tkachenko.dataaccess.entities.orderinstock.OrderInStockStatesEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarPurchaseOrderInStockCoreInOrderInOrderResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private UUID carInStockId;
    private BigDecimal price;
    private OrderInStockStatesEnum stateEnum;
}
