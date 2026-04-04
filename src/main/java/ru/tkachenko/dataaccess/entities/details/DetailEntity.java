package ru.tkachenko.businesslogic.domain.details.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.dataaccess.entities.components.PriceEntity;
import ru.tkachenko.dataaccess.entities.details.SupportedModelsConverter;

import java.util.HashMap;
import java.util.HashSet;

@Getter
@Entity(name="details")
@Table(name="details")
@NoArgsConstructor
@SuperBuilder
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="detail_type",
        discriminatorType = DiscriminatorType.STRING)
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE details SET removed = true WHERE id = ?")
public abstract class DetailEntity extends BaseEntity {

    protected String variant;

    @Embedded
    protected PriceEntity price;

    @Convert(converter = SupportedModelsConverter.class)
    @Column(name="supported_models")
    protected HashMap<String, HashSet<String>> supportedModels;

}
