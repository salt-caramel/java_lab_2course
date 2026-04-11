package ru.tkachenko.businesslogic.domain.cars.models;

import lombok.Getter;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

@Getter
public class EngineCapacity{

    private double value;
    public EngineCapacity(double value) {
        if (value <= 0){throw new DomainValidationException("Значение объёма двигателя должно быть положительным");}
        this.value = value;
    }

}
