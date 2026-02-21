package ru.tkachenko.dataaccess.requestforatestdriverepositories;

import ru.tkachenko.businesslogic.domain.requestsforatestdrive.RequestForATestDrive;
import ru.tkachenko.businesslogic.domain.systemadministrators.SystemAdministrator;

import java.util.Collection;
import java.util.UUID;

public interface RequestForATestDriveRepository {
    RequestForATestDrive getById(UUID requestForATestDriveId);
    void add(RequestForATestDrive requestForATestDrive);
    void deleteById(UUID requestForATestDriveId);
    Collection<RequestForATestDrive> getValues();
}
