package ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities;


import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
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
    private Client client;
    @Setter
    private TestDriveCar testDriveCar;
    private Instant dateAndTime;
}

