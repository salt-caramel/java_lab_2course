package ru.tkachenko.businesslogic.domain.testdrivecars;

import lombok.*;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestDriveCar {
    private UUID id;
    @Setter
    private CarInOrder carInStock;
}
