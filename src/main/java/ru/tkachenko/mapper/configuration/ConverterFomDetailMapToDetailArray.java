package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ConverterFomDetailMapToDetailArray extends AbstractConverter<HashMap<Class<? extends Detail>, Detail>, ArrayList<UUID>> {
    @Override
    protected ArrayList<UUID> convert(HashMap<Class<? extends Detail>, Detail> source) {
        ArrayList<UUID> result = new ArrayList<>();
        for (var i: source.values()){
            result.add(i.getId());
        }
        return result;
    }
}
