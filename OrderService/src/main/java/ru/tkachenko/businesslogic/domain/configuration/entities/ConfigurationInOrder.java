package ru.tkachenko.businesslogic.domain.configuration.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;

import java.util.HashMap;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class ConfigurationInOrder implements Cloneable{

    private UUID id;
    private Boolean isDefault = true;
    @Setter
    private HashMap<Class<? extends DetailInOrder>, DetailInOrder> details;

    public ConfigurationInOrder(HashMap<Class<? extends DetailInOrder>, DetailInOrder> details){
        this.details = details;
    }

    public ConfigurationInOrder(UUID id, HashMap<Class<? extends DetailInOrder>, DetailInOrder> details){
       this.id = id;
       this.details = details;
    }

    public ConfigurationInOrder clone(){
        ConfigurationInOrder clone = new ConfigurationInOrder();
        clone.details = new HashMap<>();
        clone.details.putAll(details);
        clone.isDefault = false;
        clone.id = UUID.randomUUID();
        return clone;
    }

    public void addDetailToSpecificConfiguration(DetailInOrder detail){
        if(isDefault) throw new DomainValidationException("Нельзя менять стандартную конфигурацию");
        details.put(detail.getClass(), detail);
    }

    public void addDetailToBaseConfiguration(DetailInOrder detail){
        if(!isDefault) throw new DomainValidationException("Нельзя менять специфическую конфигурацию");
        details.put(detail.getClass(), detail);
    }
}
