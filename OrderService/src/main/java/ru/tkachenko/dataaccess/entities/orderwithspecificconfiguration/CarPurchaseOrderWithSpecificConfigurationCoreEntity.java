package ru.tkachenko.dataaccess.entities.orderwithspecificconfiguration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;

import java.util.UUID;

@Getter
@Entity(name="orders_with_specific_configuration")
@Table(name="orders_with_specific_configuration")
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_with_specific_configuration SET removed = true WHERE id = ?")
public class CarPurchaseOrderWithSpecificConfigurationCoreEntity extends BaseInOrderEntityGeneratedId {

    @Column(name="client_id")
    private UUID clientId;
    @Column(name="manager_id")
    private UUID managerId;
    @Column(name="car_in_stock_id")
    private UUID carInStockId;
    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name="car_id")
    @Setter
    private CarInOrderInOrderEntity carInOrder;
    @Setter
    @Embedded
    private PriceEntity price;
    @Setter
    @Enumerated(EnumType.STRING)
    private OrderWithSpecificConfigurationStateEnum state;
}
