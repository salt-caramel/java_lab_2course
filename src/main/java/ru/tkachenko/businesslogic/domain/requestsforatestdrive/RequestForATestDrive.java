package ru.tkachenko.businesslogic.domain.requestsforatestdrive;

import java.time.LocalDateTime;
import java.util.UUID;

public class RequestForATestDrive {
    private UUID requestId;
    private UUID clientId;
    private UUID carId;
    private LocalDateTime dateAndTime;
}
