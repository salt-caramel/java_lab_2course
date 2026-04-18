package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @Operation(summary = "получение машины",
            description = "получение машины по её id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<CarResponseDTO> getCarInStock(@PathVariable UUID id){
        CarResponseDTO carResponseDTO = carInStockService.viewCar(id);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение машин в наличии",
            description = "возвращает страницу машин в соответствии с запросом")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<Page<CarResponseDTO>> getCarsInStock(Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.viewCars(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "фильтрация машин",
        description = "возвращает определённое число машин, в соответствии с параметрами пагинации, которые соответсвуют заданным параметрам-фильтрам")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<Page<CarResponseDTO>> searchCarsInStock(
            @ModelAttribute FilterContext filterContext, Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.searchCars(filterContext, pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "создание машины в наличии",
            description = "создаёт машину в соответствии с запросом и сохраняет в базу данных")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarResponseDTO> createCarInStock(@RequestBody CarRequestDTO carRequestDTO){
        CarResponseDTO carResponseDTO = carInStockService.add(carRequestDTO);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "удаление машины",
            description = "мягкое удаление машины из базы данных по указанному id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteCarInStock(@PathVariable UUID id){
        carInStockService.deleteCarInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


}
