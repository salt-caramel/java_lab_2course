package ru.tkachenko.businesslogic.domain.cars.models;

import lombok.SneakyThrows;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

public class EngineCapacity implements Cloneable{
    private double value;
    public EngineCapacity(double value) throws DomainValidationException {
        if (value <= 0){throw new DomainValidationException("Значение объёма двигателя должно быть положительным");}
        this.value = value;
    }

    public EngineCapacity clone() {
        return new EngineCapacity(value);
    }
}
