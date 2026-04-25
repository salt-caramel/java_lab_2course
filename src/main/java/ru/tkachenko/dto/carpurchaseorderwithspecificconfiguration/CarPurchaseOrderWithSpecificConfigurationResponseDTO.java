package ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
public class CarPurchaseOrderWithSpecificConfigurationResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private BigDecimal price;
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
