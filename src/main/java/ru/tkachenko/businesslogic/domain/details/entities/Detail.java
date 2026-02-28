package ru.tkachenko.businesslogic.domain.details.entities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.cars.models.Price;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
@Getter
public abstract class Detail {

    protected UUID detailId;
    @Setter
    protected String variant;
    @Setter
    protected Price price;
    protected HashMap<String, HashSet<String>> supportedModels;

    public Detail(String variant, Price price, HashMap<String, HashSet<String>> supportedModels){
        detailId = UUID.randomUUID();
        this.variant = variant;
        this.price = price;
        this.supportedModels = supportedModels;
    }
    public abstract Detail clone();
}
