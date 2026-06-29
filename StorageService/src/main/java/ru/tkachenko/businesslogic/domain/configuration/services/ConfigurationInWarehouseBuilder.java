package ru.tkachenko.businesslogic.domain.configuration.services;

import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ConfigurationInWarehouseBuilder {

    private UUID id;

    private HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse> details;

    public ConfigurationInWarehouseBuilder(){
        details = new HashMap<>();
    }

    public ConfigurationInWarehouseBuilder withDetail(DetailInWarehouse detail){
        details.put(detail.getClass(), detail);
        return this;
    }

    public ConfigurationInWarehouseBuilder withDetails(ArrayList<DetailInWarehouse> newDetails){
        for (var i : newDetails){
            details.put(i.getClass(), i);
        }
        return this;
    }

    public ConfigurationInWarehouseBuilder withId(UUID id){
        this.id = id;
        return this;
    }

    public ConfigurationInWarehouse build(){
        return new ConfigurationInWarehouse(id, details);
    }
}
