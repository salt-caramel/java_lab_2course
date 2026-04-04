package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;

@SuperBuilder
@NoArgsConstructor
@Entity(name="wheels")
@DiscriminatorValue("wheels")
public class WheelsEntity extends DetailEntity {
}
