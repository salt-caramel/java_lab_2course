package ru.tkachenko.dataaccess.sparepartrepositories;

import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;

import java.util.UUID;

public interface SparePartRepository{

    SparePart getById(UUID id);
    void add(SparePart sparePart);
}
