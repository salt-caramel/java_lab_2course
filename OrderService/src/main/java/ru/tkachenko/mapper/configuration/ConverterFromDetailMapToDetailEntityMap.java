package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInOrder;
import ru.tkachenko.dataaccess.entities.details.DetailInOrderEntity;
import ru.tkachenko.mapper.detail.DetailInOrderMapper;

import java.util.HashMap;
import java.util.Map;

@Component
public class ConverterFromDetailMapToDetailEntityMap extends AbstractConverter<Map<Class<? extends DetailInOrder>, DetailInOrder>, Map<String, DetailInOrderEntity>> {
    final private DetailInOrderMapper detailMapper;

    @Autowired
    public ConverterFromDetailMapToDetailEntityMap(DetailInOrderMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<String, DetailInOrderEntity> convert(Map<Class<? extends DetailInOrder>, DetailInOrder> source) {
        HashMap<String, DetailInOrderEntity> result = new HashMap<>();
        for (DetailInOrder detail : source.values()){
            DetailInOrderEntity detailEntity = detailMapper.toEntity(detail);
            result.put(detailEntity.getClass().getSimpleName(), detailEntity);
        }
        return result;
    }
}
