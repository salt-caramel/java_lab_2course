package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Entity(name="rudder")
@DiscriminatorValue("Rudder")
public class RudderEntity extends DetailEntity {}
