package ru.tkachenko.businesslogic.domain.configuration.services;

import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ConfigurationInOrderBuilder {

    UUID id = null;

    HashMap<Class<? extends DetailInOrder>, DetailInOrder> details;

    public ConfigurationInOrderBuilder(){
        details = new HashMap<>();
    }

    public ConfigurationInOrderBuilder withDetail(DetailInOrder detail){
        details.put(detail.getClass(), detail);
        return this;
    }

    public ConfigurationInOrderBuilder withDetails(ArrayList<DetailInOrder> newDetails){
        for (var i : newDetails){
            details.put(i.getClass(), i);
        }
        return this;
    }

    public ConfigurationInOrderBuilder withId(UUID id){
        this.id = id;
        return this;
    }

    public ConfigurationInOrder build(){
        return new ConfigurationInOrder(id, details);
    }
}
