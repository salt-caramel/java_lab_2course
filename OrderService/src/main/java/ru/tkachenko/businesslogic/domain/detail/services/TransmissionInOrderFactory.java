package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.TransmissionInOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class TransmissionInOrderFactory implements DetailInOrderFactory {

    @Override
    public TransmissionInOrder create(UUID id,  String variant, Price price, HashMap<String, HashSet<String>> supportedModels) {
        return new TransmissionInOrder(id, variant, price, supportedModels);
    }
}
