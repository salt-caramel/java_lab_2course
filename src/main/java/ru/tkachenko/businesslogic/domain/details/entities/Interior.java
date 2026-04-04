package ru.tkachenko.businesslogic.domain.details.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

@NoArgsConstructor
public class Interior extends Detail{

    public Interior(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        super(id, variant, price, supportedModels);
    }

    @Override
    public Interior clone() {
        HashMap<String, HashSet<String>> newModels = new HashMap<>();
        for (Map.Entry<String, HashSet<String>> i: supportedModels.entrySet()){
            HashSet<String> newValue = new HashSet<>();
            for(String j : i.getValue()){
                newValue.add(j);
            }
            newModels.put(i.getKey(), newValue);
        }
        return new Interior(id, variant, new Price(price.getValue()), newModels);
    }
}
