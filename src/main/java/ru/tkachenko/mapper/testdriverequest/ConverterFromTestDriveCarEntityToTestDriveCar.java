package ru.tkachenko.mapper.testdriverequest;

import org.modelmapper.AbstractConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.mapper.client.ClientMapper;
import ru.tkachenko.mapper.testdrivecar.TestDriveCarMapper;

@Component
public class ConverterFromTestDriveCarEntityToTestDriveCar extends AbstractConverter<TestDriveCarEntity, TestDriveCar> {

    final private TestDriveCarMapper testDriveCarMapper;

    @Autowired
    public ConverterFromTestDriveCarEntityToTestDriveCar(TestDriveCarMapper testDriveCarMapper){
        this.testDriveCarMapper = testDriveCarMapper;
    }

    @Override
    protected TestDriveCar convert(TestDriveCarEntity source) {
        return testDriveCarMapper.toDomain(source);
    }
}
