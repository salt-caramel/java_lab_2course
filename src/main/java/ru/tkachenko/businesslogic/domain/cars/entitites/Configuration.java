package ru.tkachenko.businesslogic.domain.cars.entitites;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

public class Configuration implements Cloneable{

    @Getter
    private UUID configurationId;

    @Getter
    @Setter
    private UUID interiorOfTheSalonId;

    @Getter
    @Setter
    private UUID rudderId;

    @Getter
    @Setter
    private UUID transmissionId;

    @Getter
    @Setter
    private UUID wheelsId;

    public Configuration(UUID interiorOfTheSalonId, UUID rudderId, UUID transmissionId, UUID wheelsId){
        this.interiorOfTheSalonId = interiorOfTheSalonId;
        this.rudderId = rudderId;
        this.wheelsId = wheelsId;
        this.transmissionId = transmissionId;
        configurationId = UUID.randomUUID();
    }

    @Override
    public Configuration clone() throws CloneNotSupportedException {
        Configuration clone = (Configuration) super.clone();
        configurationId = UUID.randomUUID();
        clone.interiorOfTheSalonId = interiorOfTheSalonId;
        clone.rudderId = rudderId;
        clone.transmissionId = transmissionId;
        clone.wheelsId = wheelsId;
        return clone;
    }
}
