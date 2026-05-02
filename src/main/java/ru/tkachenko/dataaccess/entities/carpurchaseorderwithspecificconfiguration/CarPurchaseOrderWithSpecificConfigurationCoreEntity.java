package ru.tkachenko.dataaccess.entities.carpurchaseorderwithspecificconfiguration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.dataaccess.entities.carinorder.CarInOrderEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;

import java.util.UUID;

@Getter
@Entity(name="orders_with_specific_configuration")
@Table(name="orders_with_specific_configuration")
@NoArgsConstructor
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE orders_with_specific_configuration SET removed = true WHERE id = ?")
public class CarPurchaseOrderWithSpecificConfigurationCoreEntity extends BaseEntity {

    @Column(name="client_id")
    private UUID clientId;
    @Column(name="manager_id")
    private UUID managerId;
    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name="car_id")
    @Setter
    private CarInOrderEntity carInOrder;
    @Setter
    @Embedded
    private PriceEntity price;
    @Setter
    @Enumerated(EnumType.STRING)
    private OrderWithSpecificConfigurationStateEnum stateEnum;
}
