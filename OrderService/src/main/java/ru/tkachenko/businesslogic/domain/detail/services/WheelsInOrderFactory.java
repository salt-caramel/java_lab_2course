package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.WheelsInOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class WheelsInOrderFactory implements DetailInOrderFactory {

    @Override
    public WheelsInOrder create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new WheelsInOrder(id, variant, price, supportedModels);
    }
}
