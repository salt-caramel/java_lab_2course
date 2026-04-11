package ru.tkachenko.businesslogic.domain.configurations.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.HashMap;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class CarConfiguration implements Cloneable{

    private UUID id;
    @Setter
    private HashMap<Class<? extends Detail>, Detail> details;

    public CarConfiguration(HashMap<Class<? extends Detail>, Detail> details){
        this.details = details;
    }

    public CarConfiguration clone(){
        CarConfiguration clone = new CarConfiguration();
        clone.details = new HashMap<>();
        clone.details.putAll(details);
        return clone;
    }

    public void addDetail(Detail detail){
        details.put(detail.getClass(), detail);
    }
}
