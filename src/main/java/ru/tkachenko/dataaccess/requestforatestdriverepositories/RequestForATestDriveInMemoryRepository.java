package ru.tkachenko.dataaccess.requestforatestdriverepositories;

import ru.tkachenko.businesslogic.domain.requestsforatestdrive.RequestForATestDrive;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class RequestForATestDriveInMemoryRepository implements RequestForATestDriveRepository{

    private HashMap<UUID, RequestForATestDrive> repository = new HashMap<>();

    @Override
    public RequestForATestDrive getById(UUID requestForATestDriveId) {
        return repository.get(requestForATestDriveId);
    }

    @Override
    public void add(RequestForATestDrive requestForATestDrive) {
        repository.put(requestForATestDrive.getRequestId(), requestForATestDrive);
    }

    @Override
    public void deleteById(UUID requestForATestDriveId) {
        repository.remove(requestForATestDriveId);
    }

    @Override
    public Collection<RequestForATestDrive> getValues() {
        return repository.values();
    }
}
