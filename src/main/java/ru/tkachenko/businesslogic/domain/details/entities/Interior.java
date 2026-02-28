package ru.tkachenko.businesslogic.domain.details.entities;

import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Interior extends Detail{
    public Interior(String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        super(variant, price, supportedModels);
    }

    @Override
    public Detail clone() {
        HashMap<String, HashSet<String>> newModels = new HashMap<>();
        for (Map.Entry<String, HashSet<String>> i: supportedModels.entrySet()){
            HashSet<String> newValue = new HashSet<>();
            for(String j : i.getValue()){
                newValue.add(j);
            }
            newModels.put(i.getKey(), newValue);
        }
        return new Interior(variant, price.clone(), newModels);
    }
}
