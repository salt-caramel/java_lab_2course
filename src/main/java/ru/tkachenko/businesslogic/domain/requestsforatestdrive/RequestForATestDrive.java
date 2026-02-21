package ru.tkachenko.businesslogic.domain.requestsforatestdrive;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

public class RequestForATestDrive {
    @Getter
    private UUID requestId;
    private UUID clientId;
    private UUID carId;
    private LocalDateTime dateAndTime;
}
