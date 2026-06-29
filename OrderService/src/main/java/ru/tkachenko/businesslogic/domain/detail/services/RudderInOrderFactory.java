package ru.tkachenko.businesslogic.domain.detail.services;


import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.RudderInOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class RudderInOrderFactory implements DetailInOrderFactory {

    @Override
    public RudderInOrder create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new RudderInOrder(id, variant, price, supportedModels);
    }
}
