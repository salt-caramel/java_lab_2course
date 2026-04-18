package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.CarPurchaseOrderWithSpecificConfigurationService;
import ru.tkachenko.dto.carpurchaseorderinstock.CarPurchaseOrderInStockCoreResponseDTO;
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

    @Operation(summary = "создание заказа на машину со специальной конфигурацией",
            description = "создаёт заказ на машину со специальной конфигурацией в соответствии с запросом и сохраняет в базу данных")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationResponseDTO> createOrderWithSpecificConfiguration(
            @RequestBody CarPurchaseOrderWithSpecificConfigurationCoreRequestDTO carPurchaseOrderWithSpecificConfigurationCoreRequestDTO){
        CarPurchaseOrderWithSpecificConfigurationResponseDTO carPurchaseOrderWithSpecificConfigurationResponseDTO =
                carPurchaseOrderWithSpecificConfigurationService.add(carPurchaseOrderWithSpecificConfigurationCoreRequestDTO);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "получение заказа на машину со специальной конфигурацией",
            description = "получение заказа на машину со специальной конфигурацией по её id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationResponseDTO> getOrderWithSpecificConfiguration(@PathVariable UUID id){
        CarPurchaseOrderWithSpecificConfigurationResponseDTO carPurchaseOrderWithSpecificConfigurationResponseDTO =
                carPurchaseOrderWithSpecificConfigurationService.getCarPurchaseOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение заказов со специальной конфигурацией",
            description = "возвращает страницу заказов со специальной конфигурацией в соответствии с запросом")
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Page<CarPurchaseOrderWithSpecificConfigurationResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<CarPurchaseOrderWithSpecificConfigurationResponseDTO> page = carPurchaseOrderWithSpecificConfigurationService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "удаление заказа на машину со специальной конфигурацией",
            description = "мягкое удаление заказа на машину со специальной конфигурацией по указанному id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Void> deleteOrderWithSpecificConfiguration(@PathVariable UUID id){
        carPurchaseOrderWithSpecificConfigurationService.deleteOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "согласование заказа на машину со специальной конфигурацией администратором склада",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"согласовано с адсинимтратором склада\", а потом на \"оэидает оплаты\"")
    @PatchMapping("/{id}/approveByWarehouseAdmin")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> approveByWarehouseAdmin(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.approveByWarehouseAdmin(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"оплачен\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"оплачен\", а потом на \"ожидает доставки машины\"")
    @PatchMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> payment(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.payment(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"готов к выдаче\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"готов к выдаче\"")
    @PatchMapping("/{id}/readyForIssue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> readyForIssue(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.readyForIssue(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"завершён\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"завершён\"")
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> complete(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.complete(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"отменён\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"отменён\"")
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Void> cancel(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.cancel(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

}
