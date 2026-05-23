package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.InteriorInWarehouse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class InteriorInWarehouseFactory implements DetailInWarehouseFactory {

    @Override
    public InteriorInWarehouse create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve) {
        return new InteriorInWarehouse(id, variant, price, supportedModels, remains, reserve);
    }
}
