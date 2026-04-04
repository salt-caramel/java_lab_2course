package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;
import ru.tkachenko.mapper.detail.DetailMapper;

import java.util.HashMap;

@Component
public class ConverterFromDetailEntityMapToDetailMap extends AbstractConverter<HashMap<String, DetailEntity>, HashMap<Class<? extends Detail>, Detail>> {
    final private DetailMapper detailMapper;

    @Autowired
    public ConverterFromDetailEntityMapToDetailMap(DetailMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected HashMap<Class<? extends Detail>, Detail> convert(HashMap<String, DetailEntity> source) {
        HashMap<Class<? extends Detail>, Detail> result = new HashMap<>();
        for (DetailEntity detailEntity : source.values()){
            Detail detail = detailMapper.toDomain(detailEntity);
            result.put(detail.getClass(), detail);
        }
        return result;
    }


}
