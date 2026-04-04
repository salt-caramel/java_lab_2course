package ru.tkachenko.mapper.detail;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.*;
import ru.tkachenko.businesslogic.domain.details.entities.DetailEntity;
import ru.tkachenko.businesslogic.domain.details.services.*;
import ru.tkachenko.dataaccess.entities.details.InteriorEntity;
import ru.tkachenko.dataaccess.entities.details.RudderEntity;
import ru.tkachenko.dataaccess.entities.details.TransmissionEntity;
import ru.tkachenko.dataaccess.entities.details.WheelsEntity;
import ru.tkachenko.dto.details.DetailRequestDTO;
import ru.tkachenko.dto.details.DetailResponseDTO;
import ru.tkachenko.mapper.MyMappingException;

@Component
public class DetailMapper {
    final private ModelMapper mapper;

    private DetailBuilder detailBuilder;

    public DetailMapper(){
        mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);
        TypeMap<Detail, DetailResponseDTO> propertyMapper =
                mapper.emptyTypeMap(Detail.class, DetailResponseDTO.class);
        propertyMapper.addMappings(
                mapper->{
                    mapper.map(src->src.getPrice().getValue(), DetailResponseDTO::setPrice);
                    mapper.using( new ConverterFromDetailClassToString())
                            .map(src->src, DetailResponseDTO::setDiscriminatorValue);
                }
        );

        propertyMapper.implicitMappings();
    }

    public Detail toDomain(DetailRequestDTO requestDTO){
        String detailType = requestDTO.getDiscriminatorValue();
        switch (detailType) {
            case "Interior" -> detailBuilder = new DetailBuilder(new InteriorFactory());
            case "Rudder" -> detailBuilder = new DetailBuilder(new RudderFactory());
            case "Transmission" -> detailBuilder = new DetailBuilder(new TransmissionFactory());
            case "Wheels" -> detailBuilder = new DetailBuilder(new WheelsFactory());
            case null, default -> throw new IllegalArgumentException("такого типа узла нет");
        }
        return detailBuilder
                .withVariant(requestDTO.getVariant())
                .withPrice(new Price(requestDTO.getPrice()))
                .withModels(requestDTO.getSupportedModels())
                .build();
    }

    public DetailEntity toEntity(Detail detail){
        if (detail instanceof Interior){
            return mapper.map(detail, InteriorEntity.class);
        }else if(detail instanceof Rudder){
            return mapper.map(detail, RudderEntity.class);
        }else if(detail instanceof Wheels){
            return mapper.map(detail, WheelsEntity.class);
        }else if(detail instanceof Transmission){
            return mapper.map(detail, TransmissionEntity.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public Detail toDomain(DetailEntity entity){
        if (entity instanceof InteriorEntity ){
            return mapper.map(entity, Interior.class);
        }else if(entity instanceof RudderEntity){
            return mapper.map(entity, Rudder.class);
        }else if(entity instanceof WheelsEntity){
            return mapper.map(entity, Wheels.class);
        }else if(entity instanceof TransmissionEntity){
            return mapper.map(entity, Transmission.class);
        }
        throw new MyMappingException("невозможный вид детали");
    }

    public DetailResponseDTO toResponse(Detail detail){
        return mapper.map(detail, DetailResponseDTO.class);
    }
}
