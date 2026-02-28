package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.CarDealershipManager;
import ru.tkachenko.dataaccess.cardealermanagerrepositories.CarDealershipManagerRepository;

@AllArgsConstructor
public class CarDealershipService {
    CarDealershipManagerRepository carDealershipManagerRepository;

    public CarDealershipManager add(){
        CarDealershipManager manager = new CarDealershipManager();
        carDealershipManagerRepository.add(manager);
        return manager;
    }
}
