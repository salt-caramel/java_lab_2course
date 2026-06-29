package ru.tkachenko.businesslogic.domain.detail.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.tkachenko.businesslogic.domain.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class DetailInOrder {

    protected UUID id;
    protected String variant;
    protected Price price;
    protected HashMap<String, HashSet<String>> supportedModels;
}
