package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;
import ru.tkachenko.mapper.detail.DetailMapper;

import java.util.HashMap;

@Component
public class ConverterFromDetailMapToDetailEntityMap extends AbstractConverter<HashMap<Class<? extends Detail>, Detail>, HashMap<String, DetailEntity>> {
    final private DetailMapper detailMapper;

    @Autowired
    public ConverterFromDetailMapToDetailEntityMap(DetailMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected HashMap<String, DetailEntity> convert(HashMap<Class<? extends Detail>, Detail> source) {
        HashMap<String, DetailEntity> result = new HashMap<>();
        for (Detail detail : source.values()){
            DetailEntity detailEntity = detailMapper.toEntity(detail);
            result.put(detailEntity.getClass().getSimpleName(), detailEntity);
        }
        return result;
    }
}
