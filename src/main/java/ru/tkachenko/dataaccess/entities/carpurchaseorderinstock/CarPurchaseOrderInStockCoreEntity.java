package ru.tkachenko.dataaccess.entities.carpurchaseorderinstock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;

@Getter
@NoArgsConstructor
@Entity(name="orders_in_stock")
@Table(name="orders_in_stock")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_in_stock SET removed = true WHERE id = ?")
public class CarPurchaseOrderInStockCoreEntity extends BaseEntity {

    @ManyToOne
    @JoinColumn(name="client_id")
    private ClientEntity client;
    @ManyToOne
    @JoinColumn(name="manager_id")
    private CarDealershipManagerEntity manager;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="car_id")
    private CarInOrderEntity carInOrder;
    @Setter
    @Embedded
    private PriceEntity price;
    @Setter
    @Enumerated(EnumType.STRING)
    private OrderInStockStatesEnum stateEnum;

}
