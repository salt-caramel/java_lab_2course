package ru.tkachenko.businesslogic.domain.detail.entities;

import lombok.NoArgsConstructor;
import ru.tkachenko.businesslogic.domain.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@NoArgsConstructor
public class InteriorInWarehouse extends DetailInWarehouse {

    public InteriorInWarehouse(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels, Integer remains, Integer reserve) {
        super(id, variant, price, supportedModels, remains, reserve);
    }
}
