package ru.tkachenko.dataaccess.detailrepositories;

import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.MissingDataException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class DetailInMemoryRepository implements DetailRepository {

    private HashMap<UUID, Detail> repository = new HashMap<>();

    @Override
    public Detail getById(UUID detailId) {
        if (!repository.containsKey(detailId)) throw new MissingDataException("данных по данной запчасти не найдено");
        return repository.get(detailId);
    }

    @Override
    public void deleteById(UUID detailId) {
        repository.remove(detailId);
    }

    @Override
    public void add(Detail detail) {
        repository.put(detail.getDetailId(), detail);
    }

    @Override
    public Collection<Detail> getValues() {
        return repository.values();
    }
}
