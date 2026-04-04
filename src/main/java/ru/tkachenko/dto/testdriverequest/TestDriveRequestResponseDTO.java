package ru.tkachenko.dto.testdriverequest;

import lombok.Getter;
import lombok.Setter;
import ru.tkachenko.dto.client.ClientResponseDTO;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;

import java.time.Instant;
import java.util.UUID;

@Getter
public class TestDriveRequestResponseDTO {
    private UUID id;
    @Setter
    private ClientResponseDTO clientResponseDTO;
    @Setter
    private TestDriveCarResponseDTO testDriveCarResponseDTO;
    private Instant dateAndTime;
}
