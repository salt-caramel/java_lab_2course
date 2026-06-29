package ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities;


import lombok.*;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestDriveRequest {
    private UUID id;
    @Setter
    private UUID clientId;
    @Setter
    private TestDriveCar testDriveCar;
    private Instant dateAndTime;
}

