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
public class ConverterFromDetailMapToDetailEntityMap extends AbstractConverter<Map<Class<? extends DetailInWarehouse>, DetailInWarehouse>, Map<String, DetailInWarehouseEntity>> {
    final private DetailInWarehouseMapper detailMapper;

    @Autowired
    public ConverterFromDetailMapToDetailEntityMap(DetailInWarehouseMapper detailMapper){
        this.detailMapper = detailMapper;
    }

    @Override
    protected Map<String, DetailInWarehouseEntity> convert(Map<Class<? extends DetailInWarehouse>, DetailInWarehouse> source) {
        HashMap<String, DetailInWarehouseEntity> result = new HashMap<>();
        for (DetailInWarehouse detail : source.values()){
            DetailInWarehouseEntity detailEntity = detailMapper.toEntity(detail);
            result.put(detailEntity.getClass().getSimpleName(), detailEntity);
        }
        return result;
    }
}
