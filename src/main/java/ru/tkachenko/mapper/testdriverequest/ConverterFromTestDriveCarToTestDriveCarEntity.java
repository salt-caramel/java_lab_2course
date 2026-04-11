package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.mapper.testdrivecar.TestDriveCarMapper;

@Component
public class ConverterFromTestDriveCarToTestDriveCarEntity extends AbstractConverter<TestDriveCar, TestDriveCarEntity> {

    final private TestDriveCarMapper testDriveCarMapper;

    @Autowired
    public ConverterFromTestDriveCarToTestDriveCarEntity(TestDriveCarMapper testDriveCarMapper){
        this.testDriveCarMapper = testDriveCarMapper;
    }

    @Override
    protected TestDriveCarEntity convert(TestDriveCar source) {
        return testDriveCarMapper.toEntity(source);
    }
}
