package ru.tkachenko.dataaccess.entities.assemblycarpurchaseorderwithspecificconfiguration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.domain.orders.assemblycarpurchaseorderswithaspecificconfiguration.models.AssemblyOrderCarWithSpecificConfigurationType;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;

import java.util.UUID;

@Getter
@Entity(name="assembly_orders_with_specific_configuration")
@Table(name="assembly_orders_with_specific_configuration")
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_with_specific_configuration SET removed = true WHERE id = ?")
public class AssemblyCarPurchaseOrderWithSpecificConfigurationCoreEntity extends BaseInWarehouseEntityGeneratedId {

    @Column(name="source_order_id")
    private UUID sourceOrderId;
    @Column(name="warehouse_admin_id")
    private UUID warehouseAdminId;
    @ManyToOne
    @JoinColumn(name="car_id")
    @Setter
    private CarInStockInWarehouseEntity carInStock;
    @ManyToOne
    @JoinColumn(name="configuration_id")
    @Setter
    private ConfigurationInWarehouseEntity configuration;
    @Setter
    @Enumerated(EnumType.STRING)
    private AssemblyOrderWithSpecificConfigurationStateEnum state;
    @Setter
    @Enumerated(EnumType.STRING)
    private AssemblyOrderCarWithSpecificConfigurationType type;
}
