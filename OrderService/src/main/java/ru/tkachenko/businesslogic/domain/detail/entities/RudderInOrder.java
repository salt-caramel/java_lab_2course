package ru.tkachenko.businesslogic.domain.detail.entities;

import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.domain.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;


@NoArgsConstructor
public class RudderInOrder extends DetailInOrder{
    public RudderInOrder(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        super(id, variant, price, supportedModels);
    }

}
