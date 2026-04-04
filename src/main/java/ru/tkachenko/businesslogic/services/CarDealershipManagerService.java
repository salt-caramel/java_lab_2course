package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cardealershipmanagers.entities.CarDealershipManager;
import ru.tkachenko.dataaccess.entities.cardealershipmanger.CarDealershipManagerEntity;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerRequestDTO;
import ru.tkachenko.dataaccess.repositories.cardealermanagerrepositories.CarDealershipManagerJpaRepository;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerResponseDTO;
import ru.tkachenko.mapper.cardealershipmanager.CarDealershipManagerMapper;

import java.util.UUID;

@Transactional
@Service
public class CarDealershipManagerService {
    final private CarDealershipManagerJpaRepository carDealershipManagerRepository;
    final private CarDealershipManagerMapper mapper;

    @Autowired
    public CarDealershipManagerService(CarDealershipManagerJpaRepository repository, CarDealershipManagerMapper mapper){
        carDealershipManagerRepository=repository;
        this.mapper = mapper;
    }

    public CarDealershipManagerResponseDTO save(CarDealershipManagerRequestDTO managerDTO){
        CarDealershipManager manager = mapper.toDomain(managerDTO);
        CarDealershipManagerEntity entity = mapper.toEntity(manager);
        entity = carDealershipManagerRepository.save(entity);
        manager = mapper.toDomain(entity);
        return mapper.toResponse(manager);
    }

    public void deleteCarDealershipManager(UUID id){
        carDealershipManagerRepository.deleteById(id);
    }


}
