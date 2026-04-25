package ru.tkachenko.dto.testdriverequest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
public class TestDriveRequestResponseDTO {
    private UUID id;
    private UUID clientId;
    private TestDriveCarResponseDTO testDriveCarResponseDTO;
    private Instant dateAndTime;
}
