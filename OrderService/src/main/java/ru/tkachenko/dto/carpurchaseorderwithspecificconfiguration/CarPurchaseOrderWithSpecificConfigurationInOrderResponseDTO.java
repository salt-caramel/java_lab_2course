package ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dataaccess.entities.orderwithspecificconfiguration.OrderWithSpecificConfigurationStateEnum;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private BigDecimal price;
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
