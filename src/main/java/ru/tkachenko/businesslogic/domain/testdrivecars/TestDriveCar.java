package ru.tkachenko.businesslogic.domain.testdrivecars;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;

import java.util.UUID;

@Getter
@Builder
public class TestDriveCar {
    private UUID id;
    @Setter
    private Car car;
}
