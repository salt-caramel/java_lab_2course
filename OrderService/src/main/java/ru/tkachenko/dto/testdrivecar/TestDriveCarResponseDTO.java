package ru.tkachenko.dto.testdrivecar;

import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dto.car.CarResponseInOrderDTO;

import java.util.UUID;

@Data
@NoArgsConstructor
public class TestDriveCarResponseDTO {
    private UUID id;
    private CarResponseInOrderDTO carResponseDTO;
}
