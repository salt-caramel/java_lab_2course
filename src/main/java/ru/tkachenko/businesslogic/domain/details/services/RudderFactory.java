package ru.tkachenko.businesslogic.domain.details.services;

import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.entities.Rudder;

import java.util.HashMap;
import java.util.HashSet;

public class RudderFactory implements DetailFactory{
    @Override
    public Detail create(String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new Rudder(null, variant, price, supportedModels);
    }
}
