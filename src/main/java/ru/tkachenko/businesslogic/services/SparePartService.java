package ru.tkachenko.businesslogic.services;

import ru.tkachenko.businesslogic.domain.spareparts.entities.SparePart;
import ru.tkachenko.dataaccess.carrepositories.CarRepository;
import ru.tkachenko.dataaccess.sparepartrepositories.SparePartRepository;

import java.util.HashSet;
import java.util.UUID;

public class SparePartService {
    final CarRepository carRepository;
    final SparePartRepository sparePartRepository;

    public SparePartService(SparePartRepository sparePartRepository, CarRepository carRepository){
        this.sparePartRepository = sparePartRepository;
        this.carRepository = carRepository;
    }

    public void AddCompetableModel(UUID sparePartId, String brand, String model){
        SparePart sparePart = sparePartRepository.getById(sparePartId);
        if (!sparePart.getSupportedModels().containsKey(brand)){
            sparePart.getSupportedModels().put(brand, new HashSet<String>());
        }
        sparePart.getSupportedModels().get(brand).add(model);
    }
}
