package ru.tkachenko.businesslogic.domain;

import lombok.Getter;
import ru.tkachenko.businesslogic.DomainValidationException;


@Getter
public class EnginePower {

    final private double value;
    public EnginePower(double value)  {
        if (value <= 0){throw new DomainValidationException("Значение мощности двигателя должно быть положительным");}
        this.value = value;
    }

}
