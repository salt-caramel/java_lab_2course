package ru.tkachenko.dataaccess.cardealermanagerrepositories;

import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;

import java.util.Collection;
import java.util.UUID;

public interface CarDealershipManagerRepository {

    void add(CarDealershipManager manager);
    CarDealershipManager getById(UUID managerId);
    void deleteById(UUID managerId);
    Collection<CarDealershipManager> getAll();
    void update(CarDealershipManager newManager);
}
