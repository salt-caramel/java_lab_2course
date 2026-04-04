package ru.tkachenko.businesslogic.domain.details.services;

import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.DomainValidationException;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class DetailBuilder {
    DetailFactory detailFactory;

    private String variant = null;
    private Price price = null;
    private HashMap<String, HashSet<String>> supportedModels = new HashMap<>();

    public DetailBuilder(DetailFactory detailFactory){
        this.detailFactory = detailFactory;
    }
    public DetailBuilder withVariant(String variant){
        this.variant = variant;
        return this;
    }
    public DetailBuilder withPrice(Price price){
        this.price = price;
        return this;
    }

    public DetailBuilder withModel(String brand, String model){
        if(!supportedModels.containsKey(brand)){
            supportedModels.put(brand, new HashSet<String>());
        }
        supportedModels.get(brand).add(model);
        return this;
    }

    public DetailBuilder withModels(ArrayList<Map.Entry<String, String>> carModels){
        for (var i : carModels){
            if(!supportedModels.containsKey(i.getKey())){
                supportedModels.put(i.getKey(), new HashSet<String>());
            }
            supportedModels.get(i.getKey()).add(i.getValue());
        }
        return this;
    }

    public Detail build() throws DomainValidationException {
        if (variant == null){throw new DomainValidationException("деталь должна иметь название");}
        if(price == null){throw new DomainValidationException("деталь должна иметь цену");}
        if(supportedModels.isEmpty()) {throw new DomainValidationException("деталь должна иметь хотя бы одну поддерживаемую модель");}

         return detailFactory.create(variant, price, supportedModels);
    }


}
