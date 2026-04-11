package ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class CarPurchaseOrderWithSpecificConfigurationResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private BigDecimal price;
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
