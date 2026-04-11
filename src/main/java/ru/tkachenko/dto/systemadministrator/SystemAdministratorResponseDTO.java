package ru.tkachenko.dto.systemadministrator;

import lombok.Getter;

import java.util.UUID;

@Getter
public class SystemAdministratorResponseDTO {
    private UUID id;
    private String name;
}
