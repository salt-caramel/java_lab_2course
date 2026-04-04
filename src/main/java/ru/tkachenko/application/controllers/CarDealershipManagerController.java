package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.CarDealershipManagerService;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerRequestDTO;
import ru.tkachenko.dto.cardealershipmanager.CarDealershipManagerResponseDTO;


import java.util.UUID;

@RestController
@RequestMapping("/dealership_manager")
public class CarDealershipManagerController {

    final private CarDealershipManagerService carDealershipManagerService;

    @Autowired
    public CarDealershipManagerController(CarDealershipManagerService carDealershipManagerService){
        this.carDealershipManagerService = carDealershipManagerService;
    }

    @PostMapping
    public ResponseEntity<CarDealershipManagerResponseDTO> createcarDealershipManager(@RequestBody CarDealershipManagerRequestDTO carDealershipManagerRequestDTO){
        CarDealershipManagerResponseDTO carDealershipManagerResponseDTO = carDealershipManagerService.save(carDealershipManagerRequestDTO);
        return new ResponseEntity<>(carDealershipManagerResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletecarDealershipManager(@PathVariable UUID id){
        carDealershipManagerService.deleteCarDealershipManager(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
