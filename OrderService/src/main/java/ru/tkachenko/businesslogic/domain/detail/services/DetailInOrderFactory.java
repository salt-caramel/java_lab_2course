package ru.tkachenko.businesslogic.domain.detail.services;


import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public interface DetailInOrderFactory {
    DetailInOrder create(UUID id, String variant, Price price, HashMap<String, HashSet<String>> supportedModels);
}
