package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.CarInStockService;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderInStockService;
import ru.tkachenko.businesslogic.services.carfilters.models.FilterContext;
import ru.tkachenko.dto.car.CarRequestDTO;
import ru.tkachenko.dto.car.CarResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/cars_in_stock")
public class CarInStockController {

    private final CarInStockService carInStockService;

    @Autowired
    public CarInStockController(CarInStockService carInStockService){
        this.carInStockService = carInStockService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarResponseDTO> getCarInStock(@PathVariable UUID id){
        CarResponseDTO carResponseDTO = carInStockService.viewCar(id);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<CarResponseDTO>> getCarsInStock(Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.viewCars(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<CarResponseDTO>> searchCarsInStock(
            @ModelAttribute FilterContext filterContext, Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.searchCars(filterContext, pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<CarResponseDTO> createCarInStock(@RequestBody CarRequestDTO carRequestDTO){
        CarResponseDTO carResponseDTO = carInStockService.add(carRequestDTO);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCarInStock(@PathVariable UUID id){
        carInStockService.deleteCarInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


}
