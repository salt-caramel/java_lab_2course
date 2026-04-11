package ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration;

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
@Entity(name="orders_with_specific_configuration")
@Table(name="orders_with_specific_configuration")
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_with_specific_configuration SET removed = true WHERE id = ?")
public class CarPurchaseOrderWithSpecificConfigurationCoreEntity extends BaseEntity {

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
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
