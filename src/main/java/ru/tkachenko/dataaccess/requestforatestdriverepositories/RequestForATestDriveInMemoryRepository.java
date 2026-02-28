package ru.tkachenko.dataaccess.requestforatestdriverepositories;

import ru.tkachenko.businesslogic.domain.requestsforatestdrive.RequestForATestDrive;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class RequestForATestDriveInMemoryRepository implements RequestForATestDriveRepository{

    private HashMap<UUID, RequestForATestDrive> repository = new HashMap<>();

    @Override
    public RequestForATestDrive getById(UUID requestForATestDriveId) throws EntiyNotFoundException{
        if (!repository.containsKey(requestForATestDriveId)) throw new EntiyNotFoundException("данных по данной заявке на тест-драйв не найдено");
        return repository.get(requestForATestDriveId);
    }

    @Override
    public void add(RequestForATestDrive requestForATestDrive) {
        if (requestForATestDrive == null) throw new IllegalArgumentException("заявка на тест-драйв не может быть полем null");
        repository.put(requestForATestDrive.getRequestId(), requestForATestDrive);
    }

    @Override
    public void deleteById(UUID requestForATestDriveId) {
        repository.remove(requestForATestDriveId);
    }

    @Override
    public Collection<RequestForATestDrive> getAll() {
        return repository.values();
    }

    @Override
    public void update(RequestForATestDrive newRequestForATestDrive) throws IllegalArgumentException, EntiyNotFoundException {
        if (newRequestForATestDrive == null) throw new IllegalArgumentException("заявка на тест-драйв не может быть полем null");
        if (!repository.containsKey(newRequestForATestDrive.getRequestId())) throw new EntiyNotFoundException("данных по данной заявке на тест-драйв не найдено");
        repository.put(newRequestForATestDrive.getRequestId(), newRequestForATestDrive);
    }
}
