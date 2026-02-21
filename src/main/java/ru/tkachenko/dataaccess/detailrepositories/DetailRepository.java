package ru.tkachenko.dataaccess.detailrepositories;

import ru.tkachenko.businesslogic.domain.details.entities.Detail;

import java.util.Collection;
import java.util.UUID;

public interface DetailRepository {
    void add(Detail detail);
    Detail getById(UUID detailId);
    void deleteById(UUID detailId);
    Collection<Detail> getValues();
}
