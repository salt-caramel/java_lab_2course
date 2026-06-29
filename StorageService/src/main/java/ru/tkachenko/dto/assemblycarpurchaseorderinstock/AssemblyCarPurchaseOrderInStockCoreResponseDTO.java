package ru.tkachenko.dto.assemblycarpurchaseorderinstock;

import lombok.*;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockType;
import ru.tkachenko.dataaccess.entities.assemblyorderinstock.AssemblyOrderInStockStatesEnum;
import ru.tkachenko.dto.car.CarInWarehouseResponseDTO;

import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssemblyCarPurchaseOrderInStockCoreResponseDTO {
    private UUID id;
    private UUID sourceOrderId;
    private UUID warehouseAdminId;
    private CarInWarehouseResponseDTO carInStock;
    private AssemblyOrderInStockStatesEnum state;
    private AssemblyOrderCarInStockType type;
}
