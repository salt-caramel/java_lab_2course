package ru.tkachenko.dto.testdriverequest;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class TestDriveRequestRequestDTO {
    private UUID id;
    @Setter
    private UUID clientId;
    @Setter
    private UUID carInTestDriveId;
    private Instant dateAndTime;

}
