package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderWithSpecificConfigurationService;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/orders_with_specific_configuration")
public class CarPurchaseOrderWithSpecificConfigurationController {

    private final CarPurchaseOrderWithSpecificConfigurationService carPurchaseOrderWithSpecificConfigurationService;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationController(
            CarPurchaseOrderWithSpecificConfigurationService carPurchaseOrderWithSpecificConfigurationService){
        this.carPurchaseOrderWithSpecificConfigurationService = carPurchaseOrderWithSpecificConfigurationService;
    }

    @PostMapping
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationResponseDTO> createOrderWithSpecificConfiguration(
            @RequestBody CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO carPurchaseOrderWithSpecificConfigurationCoreRequestDTO){
        CarPurchaseOrderWithSpecificConfigurationResponseDTO carPurchaseOrderWithSpecificConfigurationResponseDTO =
                carPurchaseOrderWithSpecificConfigurationService.add(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationResponseDTO> getOrderWithSpecificConfiguration(@PathVariable UUID id){
        CarPurchaseOrderWithSpecificConfigurationResponseDTO carPurchaseOrderWithSpecificConfigurationResponseDTO =
                carPurchaseOrderWithSpecificConfigurationService.getCarPurchaseOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderWithSpecificConfiguration(@PathVariable UUID id){
        carPurchaseOrderWithSpecificConfigurationService.deleteOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
