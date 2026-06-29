package ru.tkachenko.businesslogic.domain.configuration.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;

import java.util.HashMap;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationInWarehouse {

    private UUID id;
    @Setter
    private HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse> details;

    public ConfigurationInWarehouse(HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse> details){
        this.details = details;
    }

    public void addDetail(DetailInWarehouse detail){
        details.put(detail.getClass(), detail);
    }
}
