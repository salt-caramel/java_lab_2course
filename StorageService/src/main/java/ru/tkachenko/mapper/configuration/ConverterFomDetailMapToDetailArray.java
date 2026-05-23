package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Component
public class ConverterFomDetailMapToDetailArray extends AbstractConverter<HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse>, ArrayList<UUID>> {
    @Override
    protected ArrayList<UUID> convert(HashMap<Class<? extends DetailInWarehouse>, DetailInWarehouse> source) {
        ArrayList<UUID> result = new ArrayList<>();
        for (var i: source.values()){
            result.add(i.getId());
        }
        return result;
    }
}
