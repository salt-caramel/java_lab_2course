package ru.tkachenko.businesslogic.domain.details.services;

import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.entities.Interior;

import java.util.HashMap;
import java.util.HashSet;

public class InteriorFactory implements DetailFactory {
    @Override
    public Detail create(String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new Interior(null, variant, price, supportedModels);
    }
}
