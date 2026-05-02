package ru.tkachenko.dto.carpurchaseorderinstock;

import lombok.*;
import ru.tkachenko.dataaccess.entities.carpurchaseorderinstock.OrderInStockStatesEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarPurchaseOrderInStockCoreResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private BigDecimal price;
    private OrderInStockStatesEnum stateEnum;
}
