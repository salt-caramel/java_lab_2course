package ru.tkachenko.dto.testdrivecar;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dto.car.CarResponseDTO;

import java.util.UUID;

@Data
@NoArgsConstructor
public class TestDriveCarResponseDTO {
    private UUID id;
    private CarResponseDTO carResponseDTO;
}
