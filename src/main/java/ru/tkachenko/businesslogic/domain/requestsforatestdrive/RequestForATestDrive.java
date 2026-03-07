package ru.tkachenko.businesslogic.domain.requestsforatestdrive;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
public class RequestForATestDrive {
    private UUID requestId;
    private UUID clientId;
    private UUID carId;
    private LocalDateTime dateAndTime;

    public RequestForATestDrive(UUID clientId, UUID carId, LocalDateTime dateAndTime){
        this.requestId = UUID.randomUUID();
        this.clientId = clientId;
        this.carId = carId;
        this.dateAndTime = dateAndTime;
    }
}
