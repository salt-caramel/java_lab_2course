package ru.tkachenko.mapper.testdrivecar;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;

@Component
public class TestDriveCarMapper {
    final private ModelMapper mapper;

    @Autowired
    public TestDriveCarMapper(ConverterFromCarToCarInStockEntity converterFromCarToCarInStockEntity,
                              ConverterFromCarInStockEntityToCar converterFromCarInStockEntityToCar,
                              ConverterFromCarToCarResponseDTO converterFromCarToCarResponseDTO){
        mapper = new ModelMapper();

        mapper.getConfiguration()
                    .setFieldMatchingEnabled(true)
                    .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        TypeMap<TestDriveCar, TestDriveCarEntity> propertyMapper1 = mapper.emptyTypeMap(TestDriveCar.class, TestDriveCarEntity.class);

        propertyMapper1.addMappings(mapper->{
            mapper.using(converterFromCarToCarInStockEntity).map(TestDriveCar::getCarInStock, TestDriveCarEntity::setTestDriveCarInStock);
        });

        propertyMapper1.implicitMappings();

        TypeMap<TestDriveCarEntity, TestDriveCar> propertyMapper2 = mapper.emptyTypeMap(TestDriveCarEntity.class, TestDriveCar.class);

        propertyMapper2.addMappings(mapper->{
            mapper.using(converterFromCarInStockEntityToCar).map(TestDriveCarEntity::getTestDriveCarInStock, TestDriveCar::setCarInStock);
        });

        propertyMapper2.implicitMappings();

        TypeMap<TestDriveCar, TestDriveCarResponseDTO> propertyMapper3 = mapper.emptyTypeMap(TestDriveCar.class, TestDriveCarResponseDTO.class);

        propertyMapper3.addMappings(mapper->{
            mapper.using(converterFromCarToCarResponseDTO).map(TestDriveCar::getCarInStock, TestDriveCarResponseDTO::setCarResponseDTO);
        });

        propertyMapper3.implicitMappings();

    }

    public TestDriveCarEntity toEntity(TestDriveCar testDriveCar){
        return mapper.map(testDriveCar, TestDriveCarEntity.class);
    }

    public TestDriveCar toDomain(TestDriveCarEntity carEntity){
        return mapper.map(carEntity, TestDriveCar.class);
    }

    public TestDriveCarResponseDTO toResponse(TestDriveCar testDriveCar){
        return mapper.map(testDriveCar, TestDriveCarResponseDTO.class);
    }
}
