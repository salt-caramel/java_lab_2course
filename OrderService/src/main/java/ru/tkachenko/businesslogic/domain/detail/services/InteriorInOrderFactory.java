package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.InteriorInOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class InteriorInOrderFactory implements DetailInOrderFactory {

    @Override
    public InteriorInOrder create(UUID id,  String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new InteriorInOrder(id, variant, price, supportedModels);
    }
}
