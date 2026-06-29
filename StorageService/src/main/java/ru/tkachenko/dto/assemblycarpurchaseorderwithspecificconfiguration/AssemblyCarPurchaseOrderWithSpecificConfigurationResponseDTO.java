package ru.tkachenko.dto.assemblycarpurchaseorderwithspecificconfiguration;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderCarWithSpecificConfigurationType;
import ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration.AssemblyOrderWithSpecificConfigurationStateEnum;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;

import java.util.UUID;

@Data
@NoArgsConstructor
public class AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO {
    private UUID id;
    private UUID sourceOrderId;
    private UUID warehouseAdminId;
    private CarInWarehouseResponseDTO carInStock;
    private ConfigurationInWarehouseResponseDTO configuration;
    private AssemblyOrderWithSpecificConfigurationStateEnum state;
    private AssemblyOrderCarWithSpecificConfigurationType type;
}
