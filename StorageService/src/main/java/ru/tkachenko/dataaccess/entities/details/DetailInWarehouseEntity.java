package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntity;
import ru.tkachenko.dataaccess.entities.BaseInWarehouseEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;

import java.util.HashMap;
import java.util.HashSet;

@Getter
@Entity(name="details")
@Table(name="details")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="detail_type",
        discriminatorType = DiscriminatorType.STRING)
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE details SET removed = true WHERE id = ?")
public abstract class DetailInWarehouseEntity extends BaseInWarehouseEntityGeneratedId {

    protected String variant;
    @Embedded
    protected PriceEntity price;
    @Convert(converter = SupportedModelsConverter.class)
    @Column(name="supported_models")
    protected HashMap<String, HashSet<String>> supportedModels;
    protected Integer remains;
    protected Integer reserve = 0;

}
