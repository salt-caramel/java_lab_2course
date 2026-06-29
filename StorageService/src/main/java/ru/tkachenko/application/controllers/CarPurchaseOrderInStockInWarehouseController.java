package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.ServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.AssemblyCarPurchaseOrderInStockService;
import ru.tkachenko.dto.assemblycarpurchaseorderinstock.AssemblyCarPurchaseOrderInStockCoreResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/orders_in_stock")
public class CarPurchaseOrderInStockInWarehouseController {

    private final AssemblyCarPurchaseOrderInStockService assemblyCarPurchaseOrderInStockService;

    @Autowired
    public CarPurchaseOrderInStockInWarehouseController(AssemblyCarPurchaseOrderInStockService assemblyCarPurchaseOrderInStockService){
        this.assemblyCarPurchaseOrderInStockService = assemblyCarPurchaseOrderInStockService;
    }

    @Operation(summary = "получение запроса на одобрение складом заказа на машину в наличии",
            description = "получение запроса на на одобрение складом заказа на машину в наличии по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Запрос на одобрение складом заказа на машину получен"),
            @ApiResponse(responseCode = "404", description = "Запрос на изменение статуса заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<AssemblyCarPurchaseOrderInStockCoreResponseDTO> getOrderInStock(@PathVariable UUID id, ServletRequest servletRequest){
        AssemblyCarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreInOrderInOrderResponseDTO =
                assemblyCarPurchaseOrderInStockService.getById(id);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreInOrderInOrderResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение запросов на одобрение складом заказов на машины в наличии",
            description = "возвращает страницу запросов на одобрение складом заказов на машины в наличии в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список запросов на одобрение складом заказов на машину в наличии получен"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Page<AssemblyCarPurchaseOrderInStockCoreResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<AssemblyCarPurchaseOrderInStockCoreResponseDTO> page = assemblyCarPurchaseOrderInStockService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "удаление запроса на одобрение складом заказа на машину в наличии",
            description = "мягкое удаление запроса на одобрение складом заказа на машину в наличии по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Заказ на машину удалён из базы данных"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteAssembleOrderInStock(@PathVariable UUID id){
        assemblyCarPurchaseOrderInStockService.deleteAssembleOrderInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    @Operation(summary = "установление статуса заказа на машину в наличии \"готов к выдаче\"",
            description = "Отнимает единицу от числа зарезервированных машин на складе и отправляет событие \"готов к выдаче\" в микросервис заказов. В запрос передаётся айди на запрос, а не на заказ.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Событие отправлено"),
            @ApiResponse(responseCode = "404", description = "Запроса на одобрение складом заказа на машину в наличии с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/readyForIssue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> readyForIssue(@PathVariable UUID id){
        assemblyCarPurchaseOrderInStockService.readyForIssue(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }



}
