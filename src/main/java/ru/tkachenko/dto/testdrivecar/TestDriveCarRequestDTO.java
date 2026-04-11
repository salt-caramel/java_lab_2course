package ru.tkachenko.dto.testdrivecar;

import lombok.Getter;

import java.util.UUID;

@Getter
public class TestDriveCarRequestDTO {
    private UUID id;
    private UUID carId;
}
