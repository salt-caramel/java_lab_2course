package ru.tkachenko.dataaccess.entities.carinstock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.components.EngineCapacityEntity;
import ru.tkachenko.dataaccess.entities.components.EnginePowerEntity;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInWarehouseEntity;

@Getter
@SuperBuilder
@NoArgsConstructor
@Entity(name="cars_in_stock")
@Table(name="cars_in_stock")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE cars_in_stock SET removed = true WHERE id = ?")
public class CarInStockInWarehouseEntity extends BaseInWarehouseEntityGeneratedId {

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
    private ConfigurationInWarehouseEntity baseConfiguration;
    private Integer remains;
    private Integer reserve = 0;

}
