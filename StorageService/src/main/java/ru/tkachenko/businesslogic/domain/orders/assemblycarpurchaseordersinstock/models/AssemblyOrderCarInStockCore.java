package ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models;

import lombok.*;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.orderinstockstates.AssemblyOrderInStockState;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AssemblyOrderCarInStockCore {

    private UUID id;
    private UUID sourceOrderId;
    private UUID warehouseAdminId;
    private CarInWarehouse carInStock;
    @NonNull
    public AssemblyOrderInStockState state;
    @NonNull
    private AssemblyOrderCarInStockType type;

}
