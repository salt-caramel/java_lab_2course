package ru.tkachenko.application.controllers;

import jakarta.servlet.ServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderInStockService;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/orders_in_stock")
public class CarPurchaseOrderInStockController {

    private final CarPurchaseOrderInStockService carPurchaseOrderInStockService;

    @Autowired
    public CarPurchaseOrderInStockController(CarPurchaseOrderInStockService carPurchaseOrderInStockService){
        this.carPurchaseOrderInStockService = carPurchaseOrderInStockService;
    }

    @PostMapping
    public ResponseEntity<CarPurchaseOrderInStockCoreResponseDTO> createOrderInStock(
            @RequestBody CarPurchaseOrderInStockCoreRequestDTO carPurchaseOrderInStockCoreRequestDTO){
        CarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreResponseDTO =
                carPurchaseOrderInStockService.add(carPurchaseOrderInStockCoreRequestDTO);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarPurchaseOrderInStockCoreResponseDTO> getOrderInStock(@PathVariable UUID id, ServletRequest servletRequest){
        CarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreResponseDTO =
                carPurchaseOrderInStockService.getById(id);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderInStock(@PathVariable UUID id){
        carPurchaseOrderInStockService.deleteOrderInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
