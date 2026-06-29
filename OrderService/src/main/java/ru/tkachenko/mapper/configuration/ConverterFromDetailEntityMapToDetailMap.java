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
public class ConverterFromDetailEntityMapToDetailMap extends AbstractConverter<Map<String, DetailInOrderEntity>, Map<Class<? extends DetailInOrder>, DetailInOrder>> {
    final private DetailInOrderMapper detailMapper;

    @Autowired
    public ConverterFromDetailEntityMapToDetailMap(DetailInOrderMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<Class<? extends DetailInOrder>, DetailInOrder> convert(Map<String, DetailInOrderEntity> source) {
        Map<Class<? extends DetailInOrder>, DetailInOrder> result = new HashMap<>();
        for (DetailInOrderEntity detailEntity : source.values()){
            DetailInOrder detail = detailMapper.toDomain(detailEntity);
            result.put(detail.getClass(), detail);
        }
        return result;
    }


}
