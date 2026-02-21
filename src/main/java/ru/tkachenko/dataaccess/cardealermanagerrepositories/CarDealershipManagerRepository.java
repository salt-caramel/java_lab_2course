package ru.tkachenko.dataaccess.cardealermanagerrepositories;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;

import java.util.Collection;
import java.util.UUID;

public interface CarDealershipManagerRepository {
    public Collection<CarDealershipManager> getValues();
    public CarDealershipManager getValueById(UUID id);
}
