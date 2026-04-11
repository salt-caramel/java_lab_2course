package ru.tkachenko.businesslogic.domain.details.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class Detail implements Cloneable{

    protected UUID id;

    protected String variant;

    protected Price price;

    protected HashMap<String, HashSet<String>> supportedModels;

    public abstract Detail clone();
}
