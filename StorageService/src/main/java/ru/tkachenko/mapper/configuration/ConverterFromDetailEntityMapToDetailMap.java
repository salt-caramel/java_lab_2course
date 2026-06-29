package ru.tkachenko.mapper.configuration;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.dataaccess.entities.details.DetailInWarehouseEntity;
import ru.tkachenko.mapper.detail.DetailInWarehouseMapper;

import java.util.HashMap;
import java.util.Map;

@Component
public class ConverterFromDetailEntityMapToDetailMap extends AbstractConverter<Map<String, DetailInWarehouseEntity>, Map<Class<? extends DetailInWarehouse>, DetailInWarehouse>> {
    final private DetailInWarehouseMapper detailMapper;

    @Autowired
    public ConverterFromDetailEntityMapToDetailMap(DetailInWarehouseMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<Class<? extends DetailInWarehouse>, DetailInWarehouse> convert(Map<String, DetailInWarehouseEntity> source) {
        Map<Class<? extends DetailInWarehouse>, DetailInWarehouse> result = new HashMap<>();
        for (DetailInWarehouseEntity detailEntity : source.values()){
            DetailInWarehouse detail = detailMapper.toDomain(detailEntity);
            result.put(detail.getClass(), detail);
        }
        return result;
    }


}
