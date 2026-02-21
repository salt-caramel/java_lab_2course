package ru.tkachenko.businesslogic.services.carfilters.models;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.cars.models.DomainValidationException;

import java.util.List;

public interface FilterNode {
    List<Car> apply(FilterContext context) throws InvalidFilterArgumentException, DomainValidationException;
}
