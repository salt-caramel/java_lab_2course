package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;

@SuperBuilder
@NoArgsConstructor
@Entity(name="rudder")
@DiscriminatorValue("rudder")
public class RudderEntity extends DetailEntity {}
