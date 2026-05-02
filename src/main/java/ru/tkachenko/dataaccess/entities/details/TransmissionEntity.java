package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Entity(name="transmission")
@DiscriminatorValue("Transmission")
public class TransmissionEntity extends DetailEntity {
}
