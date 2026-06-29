package ru.tkachenko.businesslogic.domain.detail.services;

import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;

import java.util.*;

public class DetailInWarehouseBuilder {
    DetailInWarehouseFactory detailInWarehouseFactory;

    private UUID id = null;
    private String variant = null;
    private Price price = null;
    private HashMap<String, HashSet<String>> supportedModels = new HashMap<>();
    private Integer remains = 0;
    private Integer reserve = 0;

    public DetailInWarehouseBuilder(DetailInWarehouseFactory detailInWarehouseFactory){
        this.detailInWarehouseFactory = detailInWarehouseFactory;
    }

    public DetailInWarehouseBuilder withId(UUID id){
        this.id = id;
        return this;
    }

    public DetailInWarehouseBuilder withVariant(String variant){
        this.variant = variant;
        return this;
    }
    public DetailInWarehouseBuilder withPrice(Price price){
        this.price = price;
        return this;
    }

    public DetailInWarehouseBuilder withModel(String brand, String model){
        if(!supportedModels.containsKey(brand)){
            supportedModels.put(brand, new HashSet<String>());
        }
        supportedModels.get(brand).add(model);
        return this;
    }

    public DetailInWarehouseBuilder withModels(HashMap<String, HashSet<String>> carModels){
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

    public DetailInWarehouseBuilder withRemains(Integer remains){
        this.remains = remains;
        return this;
    }

    public DetailInWarehouseBuilder withReserve(Integer reserve){
        this.reserve = reserve;
        return this;
    }

    public DetailInWarehouse build() throws DomainValidationException {
        if (variant == null){throw new DomainValidationException("деталь должна иметь название");}
        if(price == null){throw new DomainValidationException("деталь должна иметь цену");}
        if(supportedModels.isEmpty()) {throw new DomainValidationException("деталь должна иметь хотя бы одну поддерживаемую модель");}
        if(remains < 0){throw new DomainValidationException("деталь не может быть на складе в количестве < 0");}
        if(reserve < 0){throw new DomainValidationException("деталь не может быть зарезирвирована на складе в числе < 0");}


        return detailInWarehouseFactory.create(id, variant, price, supportedModels, remains, reserve);
    }


}
