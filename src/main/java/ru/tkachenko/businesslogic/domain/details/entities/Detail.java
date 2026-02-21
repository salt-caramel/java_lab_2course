package ru.tkachenko.businesslogic.domain.details.entities;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.details.models.DetailType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class Detail {

    @Getter
    private UUID detailId;

    @Getter
    private DetailType type;

    @Getter
    @Setter
    private String variant;

    @Getter
    @Setter
    private double price;

    @Getter
    private HashMap<String, HashSet<String>> supportedModels;

    public Detail(DetailType type, String variant, double price){
        this.variant = variant;
        this.price = price;
        this.type = type;
        detailId = UUID.randomUUID();
        supportedModels = new HashMap<String, HashSet<String>>();
    }
}
