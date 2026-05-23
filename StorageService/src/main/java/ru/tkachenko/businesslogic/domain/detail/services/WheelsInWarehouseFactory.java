package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.WheelsInWarehouse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class WheelsInWarehouseFactory implements DetailInWarehouseFactory {

    @Override
    public WheelsInWarehouse create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve) {
        return new WheelsInWarehouse(id, variant, price, supportedModels, remains, reserve);
    }
}
