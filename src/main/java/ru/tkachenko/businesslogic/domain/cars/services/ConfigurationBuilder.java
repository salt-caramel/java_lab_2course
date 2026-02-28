package ru.tkachenko.businesslogic.domain.cars.services;

import ru.tkachenko.businesslogic.domain.cars.entitites.Configuration;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ConfigurationBuilder {

    HashMap<Class<? extends Detail>, UUID> details;

    public ConfigurationBuilder(){
        details = new HashMap<>();
    }

    public ConfigurationBuilder withDetail(Detail detail){
        details.put(detail.getClass(), detail.getDetailId());
        return this;
    }

    public ConfigurationBuilder withDetails(ArrayList<Detail> newDetails){
        for (var i : newDetails){
            details.put(i.getClass(), i.getDetailId());
        }
        return this;
    }

    public Configuration build(){
        return new Configuration(details);
    }
}
