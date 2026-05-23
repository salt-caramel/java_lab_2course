package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dto.testdrivecar.TestDriveCarRequestDTO;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;
import ru.tkachenko.mapper.testdrivecar.TestDriveCarMapper;

@Component
public class ConverterFromTestDriveCarToTestDriveCarResponseDTO extends AbstractConverter<TestDriveCar, TestDriveCarResponseDTO> {

    final private TestDriveCarMapper testDriveCarMapper;

    @Autowired
    public ConverterFromTestDriveCarToTestDriveCarResponseDTO(TestDriveCarMapper testDriveCarMapper){
        this.testDriveCarMapper = testDriveCarMapper;
    }

    @Override
    protected TestDriveCarResponseDTO convert(TestDriveCar source) {
        return testDriveCarMapper.toResponse(source);
    }
}
