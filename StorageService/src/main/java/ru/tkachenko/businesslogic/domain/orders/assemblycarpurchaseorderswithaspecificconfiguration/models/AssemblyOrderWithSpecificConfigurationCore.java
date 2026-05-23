package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models;

import lombok.*;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.orderwithspecificconfigurationstates.AssemblyOrderWithSpecificConfigurationState;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AssemblyOrderWithSpecificConfigurationCore {

    private UUID id;
    private UUID sourceOrderId;
    private UUID warehouseAdminId;
    private CarInWarehouse carInStock;
    private ConfigurationInWarehouse configuration;
    @NonNull
    public AssemblyOrderWithSpecificConfigurationState state;
    @NonNull
    private AssemblyOrderCarWithSpecificConfigurationType type;

}
