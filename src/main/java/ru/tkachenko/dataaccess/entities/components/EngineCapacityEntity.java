package ru.tkachenko.dataaccess.entities.components;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Embeddable
public class EngineCapacityEntity implements Cloneable{
    @Column(name="engine_capacity")
    private double value;
}
