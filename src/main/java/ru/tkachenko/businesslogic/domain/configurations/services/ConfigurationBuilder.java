package ru.tkachenko.businesslogic.domain.configurations.services;

import ru.tkachenko.businesslogic.domain.configurations.entities.CarConfiguration;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.ArrayList;
import java.util.HashMap;

public class ConfigurationBuilder {

    HashMap<Class<? extends Detail>, Detail> details;

    public ConfigurationBuilder(){
        details = new HashMap<>();
    }

    public ConfigurationBuilder withDetail(Detail detail){
        details.put(detail.getClass(), detail);
        return this;
    }

    public ConfigurationBuilder withDetails(ArrayList<Detail> newDetails){
        for (var i : newDetails){
            details.put(i.getClass(), i);
        }
        return this;
    }

    public CarConfiguration build(){
        return new CarConfiguration(details);
    }
}
