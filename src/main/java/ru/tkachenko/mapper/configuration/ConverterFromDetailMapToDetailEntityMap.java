package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.entities.details.DetailEntity;
import ru.tkachenko.mapper.detail.DetailMapper;

import java.util.HashMap;
import java.util.Map;

@Component
public class ConverterFromDetailMapToDetailEntityMap extends AbstractConverter<Map<Class<? extends Detail>, Detail>, Map<String, DetailEntity>> {
    final private DetailMapper detailMapper;

    @Autowired
    public ConverterFromDetailMapToDetailEntityMap(DetailMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<String, DetailEntity> convert(Map<Class<? extends Detail>, Detail> source) {
        HashMap<String, DetailEntity> result = new HashMap<>();
        for (Detail detail : source.values()){
            DetailEntity detailEntity = detailMapper.toEntity(detail);
            result.put(detailEntity.getClass().getSimpleName(), detailEntity);
        }
        return result;
    }
}
