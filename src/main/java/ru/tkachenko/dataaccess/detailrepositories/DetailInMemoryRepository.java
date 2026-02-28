package ru.tkachenko.dataaccess.detailrepositories;

import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.dataaccess.EntiyNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class DetailInMemoryRepository implements DetailRepository {

    private HashMap<UUID, Detail> repository = new HashMap<>();

    @Override
    public Detail getById(UUID detailId) {
        if (!repository.containsKey(detailId)) throw new EntiyNotFoundException("данных по данной детали не найдено");
        return repository.get(detailId);
    }

    @Override
    public void deleteById(UUID detailId) {
        repository.remove(detailId);
    }

    @Override
    public void add(Detail details) {
        if (details == null) throw new IllegalArgumentException("деталь не может быть полем null");
        repository.put(details.getDetailId(), details);
    }

    @Override
    public Collection<Detail> getAll() {
        return repository.values();
    }

    @Override
    public void update(Detail newDetails) {
        if (newDetails == null) throw new IllegalArgumentException("деталь не может быть полем null");
        if (!repository.containsKey(newDetails.getDetailId())) new EntiyNotFoundException("данных по данной детали не найдено");
        repository.put(newDetails.getDetailId(), newDetails);
    }
}
