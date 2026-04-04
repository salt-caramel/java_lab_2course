package ru.tkachenko.dto.systemadministrator;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Getter
public class SystemAdministratorRequestDTO {
    private UUID id;
    private String name;
}
