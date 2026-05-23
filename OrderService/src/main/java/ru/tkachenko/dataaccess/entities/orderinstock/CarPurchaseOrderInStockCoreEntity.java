package ru.tkachenko.dataaccess.entities.orderinstock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntity;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderInOrderEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;

import java.util.UUID;

@Getter
@NoArgsConstructor
@Entity(name="orders_in_stock")
@Table(name="orders_in_stock")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_in_stock SET removed = true WHERE id = ?")
public class CarPurchaseOrderInStockCoreEntity extends BaseInOrderEntityGeneratedId {

    @Column(name="client_id")
    private UUID clientId;
    @Column(name="manager_id")
    private UUID managerId;
    @Column(name="car_in_stock_id")
    private UUID carInStockId;
    @OneToOne(cascade = CascadeType.REMOVE)
    @Setter
    @JoinColumn(name="car_id")
    private CarInOrderInOrderEntity carInOrder;
    @Setter
    @Embedded
    private PriceEntity price;
    @Setter
    @Enumerated(EnumType.STRING)
    private OrderInStockStatesEnum state;

}
