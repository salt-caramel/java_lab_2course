package ru.tkachenko.businesslogic.domain.systemadministrators;

import lombok.Getter;

import java.util.UUID;

public class SystemAdministrator {

    @Getter
    private UUID systemAdministratorId = UUID.randomUUID();
}
