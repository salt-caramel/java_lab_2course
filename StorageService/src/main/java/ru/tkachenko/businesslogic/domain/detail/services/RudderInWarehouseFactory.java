package ru.tkachenko.businesslogic.domain.detail.services;


import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.RudderInWarehouse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class RudderInWarehouseFactory implements DetailInWarehouseFactory {

    @Override
    public RudderInWarehouse create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve) {
        return new RudderInWarehouse(id, variant, price, supportedModels, remains, reserve);
    }
}
