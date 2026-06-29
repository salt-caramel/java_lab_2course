package ru.tkachenko.dataaccess.entities.assemblyorderinstock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseordersinstock.models.AssemblyOrderCarInStockType;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;

import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity(name="assembly_orders_in_stock")
@Table(name="assembly_orders_in_stock")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_in_stock SET removed = true WHERE id = ?")
public class AssemblyOrderCarInStockCoreEntity extends BaseInWarehouseEntityGeneratedId {

    @Column(name="source_order_id")
    private UUID sourceOrderId;
    @Column(name="warehouse_admin_id")
    private UUID warehouseAdminId;
    @ManyToOne
    @Setter
    @JoinColumn(name="car_id")
    private CarInStockInWarehouseEntity carInStock;
    @Setter
    @Enumerated(EnumType.STRING)
    private AssemblyOrderInStockStatesEnum state;
    @Setter
    @Enumerated(EnumType.STRING)
    private AssemblyOrderCarInStockType type;


}
