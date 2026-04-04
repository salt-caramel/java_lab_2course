package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.config.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities.TestDriveRequest;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestRequestDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestResponseDTO;

@Component
public class TestDriveRequestMapper {
    final private ModelMapper mapper;

    @Autowired
    public TestDriveRequestMapper(ConverterFromClientEntityToClient converterFromClientEntityToClient,
                                  ConverterFromClientToClientEntity converterFromClientToClientEntity,
                                  ConverterFromClientToClientResponseDTO converterFromClientToClientResponseDTO,
                                  ConverterFromTestDriveCarEntityToTestDriveCar converterFromTestDriveCarEntityToTestDriveCar,
                                  ConverterFromTestDriveCarToTestDriveCarEntity converterFromTestDriveCarToTestDriveCarEntity,
                                  ConverterFromTestDriveCarToTestDriveCarResponseDTO ConverterFromTestDriveCarToTestDriveCarResponseDTO) {
        mapper = new ModelMapper();

        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(Configuration.AccessLevel.PRIVATE);

        TypeMap<TestDriveRequest, TestDriveRequestEntity> propertyMapper1 = mapper.emptyTypeMap(TestDriveRequest.class, TestDriveRequestEntity.class);
        
        propertyMapper1.addMappings(mapper->{
            mapper.using(converterFromClientToClientEntity).map(TestDriveRequest::getClient, TestDriveRequestEntity::setClient);
            mapper.using(converterFromTestDriveCarToTestDriveCarEntity).map(TestDriveRequest::getTestDriveCar, TestDriveRequestEntity::setTestDriveCar);
        });

        propertyMapper1.implicitMappings();

        TypeMap<TestDriveRequest, TestDriveRequestResponseDTO> propertyMapper2 = mapper.emptyTypeMap(TestDriveRequest.class, TestDriveRequestResponseDTO.class);

        propertyMapper2.addMappings(mapper -> {
            mapper.using(converterFromClientToClientResponseDTO).map(TestDriveRequest::getClient, TestDriveRequestResponseDTO::setClientResponseDTO);
            mapper.using(ConverterFromTestDriveCarToTestDriveCarResponseDTO).map(TestDriveRequest::getClient, TestDriveRequestResponseDTO::setTestDriveCarResponseDTO);
        });

        propertyMapper2.implicitMappings();

        TypeMap<TestDriveRequestEntity, TestDriveRequest> propertyMapper3 = mapper.emptyTypeMap(TestDriveRequestEntity.class, TestDriveRequest.class);

        propertyMapper3.addMappings(mapper->{
            mapper.using(converterFromClientEntityToClient).map(TestDriveRequestEntity::getClient, TestDriveRequest::setClient);
            mapper.using(converterFromTestDriveCarEntityToTestDriveCar).map(TestDriveRequestEntity::getTestDriveCar, TestDriveRequest::setTestDriveCar);
        });

        propertyMapper3.implicitMappings();

    }

    public TestDriveRequestEntity toEntity(TestDriveRequest testDriveRequest){
        return mapper.map(testDriveRequest, TestDriveRequestEntity.class);
    }

    public TestDriveRequest toDomain(TestDriveRequestEntity testDriveRequestEntity){
        return mapper.map(testDriveRequestEntity, TestDriveRequest.class);
    }

    public TestDriveRequestResponseDTO toResponse(TestDriveRequest testDriveRequest){
        return mapper.map(testDriveRequest, TestDriveRequestResponseDTO.class);
    }
}
