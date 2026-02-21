package ru.tkachenko.businesslogic.domain.systemadministrators;

import java.util.UUID;

public class SystemAdministrator {
    private UUID systemAdministratorId;

    public SystemAdministrator(){
        systemAdministratorId = UUID.randomUUID();
    }
}
