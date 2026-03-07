package ru.tkachenko.businesslogic.domain.cars.models;

import lombok.SneakyThrows;
import ru.tkachenko.businesslogic.domain.DomainValidationException;

public class EnginePower {
    private double value;
    public EnginePower(double value) throws DomainValidationException {
        if (value <= 0){throw new DomainValidationException("Значение мощности двигателя должно быть положительным");}
        this.value = value;
    }

    public EnginePower clone() {
        return new EnginePower(value);
    }
}
