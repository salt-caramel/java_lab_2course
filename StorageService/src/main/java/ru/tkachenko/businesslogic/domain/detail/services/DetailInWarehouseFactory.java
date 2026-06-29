package ru.tkachenko.businesslogic.domain.detail.services;


import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public interface DetailInWarehouseFactory {
    DetailInWarehouse create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve);
}
