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
public class ConverterFromDetailEntityMapToDetailMap extends AbstractConverter<Map<String, DetailEntity>, Map<Class<? extends Detail>, Detail>> {
    final private DetailMapper detailMapper;

    @Autowired
    public ConverterFromDetailEntityMapToDetailMap(DetailMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<Class<? extends Detail>, Detail> convert(Map<String, DetailEntity> source) {
        Map<Class<? extends Detail>, Detail> result = new HashMap<>();
        for (DetailEntity detailEntity : source.values()){
            Detail detail = detailMapper.toDomain(detailEntity);
            result.put(detail.getClass(), detail);
        }
        return result;
    }


}
