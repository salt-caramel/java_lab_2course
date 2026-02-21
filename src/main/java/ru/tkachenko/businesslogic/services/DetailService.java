package ru.tkachenko.businesslogic.services;

import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.util.HashSet;
import java.util.UUID;

public class DetailService {
    final CarRepository carRepository;
    final DetailRepository detailRepository;

    public DetailService(DetailRepository detailRepository, CarRepository carRepository){
        this.detailRepository = detailRepository;
        this.carRepository = carRepository;
    }

    public void AddCompetableModel(UUID sparePartId, String brand, String model){
        ru.tkachenko.businesslogic.domain.details.entities.Detail detail = detailRepository.getById(sparePartId);
        if (!detail.getSupportedModels().containsKey(brand)){
            detail.getSupportedModels().put(brand, new HashSet<String>());
        }
        detail.getSupportedModels().get(brand).add(model);
    }
}
