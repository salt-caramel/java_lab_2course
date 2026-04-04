package ru.tkachenko.dataaccess.entities.carinorder;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.businesslogic.domain.cars.models.EngineCapacity;
import ru.tkachenko.businesslogic.domain.cars.models.EnginePower;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationEntity;


@Getter
@SuperBuilder
@NoArgsConstructor
@Entity(name="cars_in_orders")
@Table(name="cars_in_orders")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE cars_in_orders SET removed = true WHERE id = ?")
public class CarInOrderEntity extends BaseEntity {

    @Setter
    @Embedded
    private PriceEntity price;
    private String brand;
    private String model;
    private String bodywork;
    @Column(name="fuel_type")
    private String fuelType;
    @Setter
    @Embedded
    private EnginePowerEntity enginePower;
    @Setter
    @Embedded
    private EngineCapacityEntity engineCapacity;
    @Column(name="gear_shift_box")
    private String gearShiftBox;
    @Column(name="vehicle_drive")
    private String vehicleDrive;
    private String color;
    @Setter
    @ManyToOne
    @JoinColumn(name="base_configuration_id")
    private ConfigurationEntity baseConfiguration;
    @Setter
    @ManyToOne
    @JoinColumn(name="configuration_id")
    private ConfigurationEntity configuration;

}
