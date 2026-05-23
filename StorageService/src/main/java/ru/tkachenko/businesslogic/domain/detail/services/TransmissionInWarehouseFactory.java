package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.TransmissionInWarehouse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class TransmissionInWarehouseFactory implements DetailInWarehouseFactory {

    @Override
    public TransmissionInWarehouse create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve) {
        return new TransmissionInWarehouse(id, variant, price, supportedModels, remains, reserve);
    }
}
