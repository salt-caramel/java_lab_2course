package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;

import java.util.*;

public class DetailInOrderBuilder {
    DetailInOrderFactory detailInOrderFactory;

    private UUID id = null;
    private String variant = null;
    private Price price = null;
    private HashMap<String, HashSet<String>> supportedModels = new HashMap<>();

    public DetailInOrderBuilder(DetailInOrderFactory detailInOrderFactory){
        this.detailInOrderFactory = detailInOrderFactory;
    }

    public DetailInOrderBuilder withId(UUID id){
        this.id = id;
        return this;
    }

    public DetailInOrderBuilder withVariant(String variant){
        this.variant = variant;
        return this;
    }
    public DetailInOrderBuilder withPrice(Price price){
        this.price = price;
        return this;
    }

    public DetailInOrderBuilder withModel(String brand, String model){
        if(!supportedModels.containsKey(brand)){
            supportedModels.put(brand, new HashSet<String>());
        }
        supportedModels.get(brand).add(model);
        return this;
    }

    public DetailInOrderBuilder withModels(HashMap<String, HashSet<String>> carModels){
        for (var i : carModels.keySet()){
            if(!supportedModels.containsKey(i)){
                supportedModels.put(i, new HashSet<String>());
            }
            for (var j : carModels.get(i)){
                supportedModels.get(i).add(j);
            }
        }
        return this;
    }

    public DetailInOrder build() throws DomainValidationException {
        if (variant == null){throw new DomainValidationException("деталь должна иметь название");}
        if(price == null){throw new DomainValidationException("деталь должна иметь цену");}
        if(supportedModels.isEmpty()) {throw new DomainValidationException("деталь должна иметь хотя бы одну поддерживаемую модель");}

         return detailInOrderFactory.create(id, variant, price, supportedModels);
    }


}
