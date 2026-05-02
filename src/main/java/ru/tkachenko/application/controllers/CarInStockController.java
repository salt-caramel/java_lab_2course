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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Машина получена"),
            @ApiResponse(responseCode = "404", description = "Машины с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CarResponseDTO> getCarInStock(@PathVariable UUID id){
        CarResponseDTO carResponseDTO = carInStockService.viewCar(id);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.OK);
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
    public ResponseEntity<Page<CarResponseDTO>> getCarsInStock(Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.viewCars(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "фильтрация машин",
        description = "возвращает определённое число машин, в соответствии с параметрами пагинации, которые соответсвуют заданным параметрам-фильтрам")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Машины получены"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<CarResponseDTO>> searchCarsInStock(
            @ModelAttribute FilterContext filterContext, Pageable pageable){
        Page<CarResponseDTO> page = carInStockService.searchCars(filterContext, pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "создание машины в наличии",
            description = "создаёт машину в соответствии с запросом и сохраняет в базу данных")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Машина добавлена в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<CarResponseDTO> createCarInStock(@RequestBody CarRequestDTO carRequestDTO){
        CarResponseDTO carResponseDTO = carInStockService.add(carRequestDTO);
        return new ResponseEntity<>(carResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "удаление машины",
            description = "мягкое удаление машины из базы данных по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Машина удалена из базы данных"),
            @ApiResponse(responseCode = "404", description = "Машины с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteCarInStock(@PathVariable UUID id){
        carInStockService.deleteCarInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


}
