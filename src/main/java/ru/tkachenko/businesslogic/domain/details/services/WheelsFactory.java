package ru.tkachenko.businesslogic.domain.details.services;

import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.entities.Wheels;

import java.util.HashMap;
import java.util.HashSet;

public class WheelsFactory implements DetailFactory{
    @Override
    public Detail create(String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new Wheels(null, variant, price, supportedModels);
    }
}
