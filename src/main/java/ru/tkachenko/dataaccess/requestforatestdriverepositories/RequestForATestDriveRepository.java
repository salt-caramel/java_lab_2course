package ru.tkachenko.dataaccess.requestforatestdriverepositories;

import ru.tkachenko.businesslogic.domain.requestsforatestdrive.RequestForATestDrive;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.UUID;

public interface RequestForATestDriveRepository {
    RequestForATestDrive getById(UUID requestForATestDriveId) throws EntiyNotFoundException;
    void add(RequestForATestDrive requestForATestDrive) throws IllegalArgumentException;
    void deleteById(UUID requestForATestDriveId);
    Collection<RequestForATestDrive> getAll();
    void update(RequestForATestDrive requestForATestDrive) throws IllegalArgumentException, EntiyNotFoundException;
}
