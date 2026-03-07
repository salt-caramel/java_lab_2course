package ru.tkachenko.businesslogic.domain.details.services;

import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.HashMap;
import java.util.HashSet;

public interface DetailFactory {
    Detail create(String variant, Price price, HashMap<String, HashSet<String>> supportedModels);
}
