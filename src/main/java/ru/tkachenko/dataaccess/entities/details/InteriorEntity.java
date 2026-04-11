package ru.tkachenko.dataaccess.entities.details;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;




@NoArgsConstructor
@Entity(name="interior")
@DiscriminatorValue("interior")
public class InteriorEntity extends DetailEntity {}
