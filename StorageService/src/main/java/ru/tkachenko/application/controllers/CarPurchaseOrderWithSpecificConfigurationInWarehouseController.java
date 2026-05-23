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
import ru.tkachenko.businesslogic.services.AssemblyCarPurchaseOrderWithSpecificConfigurationService;
import ru.tkachenko.dto.assemblycarpurchaseorderwithspecificconfiguration.AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/orders_with_specific_configuration")
public class CarPurchaseOrderWithSpecificConfigurationInWarehouseController {

    private final AssemblyCarPurchaseOrderWithSpecificConfigurationService assemblyCarPurchaseOrderWithSpecificConfigurationService;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationInWarehouseController(
            AssemblyCarPurchaseOrderWithSpecificConfigurationService assemblyCarPurchaseOrderWithSpecificConfigurationService){
        this.assemblyCarPurchaseOrderWithSpecificConfigurationService = assemblyCarPurchaseOrderWithSpecificConfigurationService;
    }

    @Operation(summary = "получение запроса на одобрение складом заказа на машину со специальной конфигурацией",
            description = "получение запроса на одобрение складом заказа на машину со специальной конфигурацией по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Запрос на одобрение складом заказа на машину со специальной конфигурацией получен"),
            @ApiResponse(responseCode = "404", description = "Запроса на одобрение складом заказа на машину со специальной конфигурацией с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO> getOrderWithSpecificConfiguration(@PathVariable UUID id){
        AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO assemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO =
                assemblyCarPurchaseOrderWithSpecificConfigurationService.getCarPurchaseOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(assemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение запросов на одобрение складом заказов на машины со специальной конфигурацией",
            description = "возвращает запросы на одобрение складом заказов на машины со специальной конфигурацией в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Запросы на одобрение складом заказов на машины со специальной конфигурацией получены"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_ADMIN')")
    public ResponseEntity<Page<AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO>> viewAllOrdersWithSpecificConfiguration(Pageable pageable){
        Page<AssemblyCarPurchaseOrderWithSpecificConfigurationResponseDTO> page = assemblyCarPurchaseOrderWithSpecificConfigurationService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }


    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"готов к выдаче\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"готов к выдаче\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ готов к выдаче"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/readyForIssue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> readyForIssue(@PathVariable UUID id){
        assemblyCarPurchaseOrderWithSpecificConfigurationService.readyForIssue(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "удаление запроса на одобрение складом заказа на машину со специальной конфигурацией",
            description = "мягкое удаление запроса на одобрение складом заказа на машину со специальной конфигурацией по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Заказ на машину со специальной конфигурацией удалён из базы данных"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину со специальной конфигурацией с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteAssembleOrderWithSpecificConfiguration(@PathVariable UUID id){
        assemblyCarPurchaseOrderWithSpecificConfigurationService.deleteOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


}
