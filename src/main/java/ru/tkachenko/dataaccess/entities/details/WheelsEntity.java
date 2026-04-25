package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Entity(name="wheels")
@DiscriminatorValue("Wheels")
public class WheelsEntity extends DetailEntity {
}
