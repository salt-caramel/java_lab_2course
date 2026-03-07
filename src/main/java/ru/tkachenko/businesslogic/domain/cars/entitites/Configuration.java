package ru.tkachenko.businesslogic.domain.cars.entitites;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

@Getter
public class Configuration implements Cloneable{

    private UUID configurationId = UUID.randomUUID();

    HashMap<Class<? extends Detail>, UUID> details;

    public Configuration(HashMap<Class<? extends Detail>, UUID> details){
        this.details = details;
    }

    private Configuration(){}

    public Configuration clone(){
        Configuration clone = new Configuration();
        clone.details = new HashMap<>();
        clone.details.putAll(details);
        return clone;
    }

    public void addDetail(Detail detail){
        details.put(detail.getClass(), detail.getDetailId());
    }
}
