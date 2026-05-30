package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.tkachenko.businesslogic.services.CarInStockInOrderServiceService;
import ru.tkachenko.dto.car.CarResponseInOrderDTO;

import java.util.UUID;

@RestController
@RequestMapping("/cars_in_stock")
public class CarInStockInOrderController {

    private final CarInStockInOrderServiceService carInStockInOrderServiceService;

    @Autowired
    public CarInStockInOrderController(CarInStockInOrderServiceService carInStockInOrderServiceService){
        this.carInStockInOrderServiceService = carInStockInOrderServiceService;
    }

    @Operation(summary = "получение машины",
            description = "получение машины по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Машина получена"),
            @ApiResponse(responseCode = "404", description = "Машины с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarResponseInOrderDTO> getCarInStock(@PathVariable UUID id){
        CarResponseInOrderDTO carInWarehouseResponseDTO = carInStockInOrderServiceService.viewCar(id);
        return new ResponseEntity<>(carInWarehouseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение машин в наличии",
            description = "возвращает страницу машин в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Машины получены"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<CarResponseInOrderDTO>> getCarsInStock(Pageable pageable){
        Page<CarResponseInOrderDTO> page = carInStockInOrderServiceService.viewCars(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }
}
