package ru.tkachenko.dto.testdrivecar;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.dto.car.CarResponseDTO;

import java.util.UUID;

@Getter
public class TestDriveCarResponseDTO {
    private UUID id;
    @Setter
    private CarResponseDTO carResponseDTO;
}
