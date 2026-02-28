package ru.tkachenko.businesslogic.domain.details.entities;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class Wheels extends Detail{

    public Wheels(String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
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
        return new Wheels(variant, price.clone(), newModels);
    }
}
