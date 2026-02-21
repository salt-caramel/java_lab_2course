package ru.tkachenko.businesslogic.domain.spareparts.entities;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.spareparts.models.SparePartType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class SparePart{

    @Getter
    private UUID sparePartId;

    @Getter
    private SparePartType type;

    @Getter
    @Setter
    private String variant;

    @Getter
    @Setter
    private double price;

    @Getter
    private HashMap<String, HashSet<String>> supportedModels;

    public SparePart(SparePartType type, String variant, double price){
        this.variant = variant;
        this.price = price;
        this.type = type;
        sparePartId = UUID.randomUUID();
        supportedModels = new HashMap<String, HashSet<String>>();
    }
}
