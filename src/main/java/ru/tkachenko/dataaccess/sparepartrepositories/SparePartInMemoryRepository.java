package ru.tkachenko.dataaccess.sparepartrepositories;

import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;
import ru.tkachenko.dataaccess.MissingDataException;

import java.util.HashMap;
import java.util.UUID;

public class SparePartInMemoryRepository implements SparePartRepository{

    private HashMap<UUID, SparePart> repository = new HashMap<>();

    @Override
    public SparePart getById(UUID id) {
        if (!repository.containsKey(id)) throw new MissingDataException("данных по данной запчасти не найдено");
        return repository.get(id);
    }

    @Override
    public void add(SparePart sparePart) {
        repository.put(sparePart.getSparePartId(), sparePart);
    }
}
