package ru.tkachenko.dataaccess.entities.components;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Getter
@AllArgsConstructor
@Embeddable
public class EnginePowerEntity {
    @Column(name="engine_power")
    private double value;
}
