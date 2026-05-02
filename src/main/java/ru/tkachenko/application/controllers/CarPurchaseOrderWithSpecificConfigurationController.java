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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Заказ создан и добавлен в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ получен"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationResponseDTO> getOrderWithSpecificConfiguration(@PathVariable UUID id){
        CarPurchaseOrderWithSpecificConfigurationResponseDTO carPurchaseOrderWithSpecificConfigurationResponseDTO =
                carPurchaseOrderWithSpecificConfigurationService.getCarPurchaseOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение заказов со специальной конфигурацией",
            description = "возвращает страницу заказов со специальной конфигурацией в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ завершён"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Page<CarPurchaseOrderWithSpecificConfigurationResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<CarPurchaseOrderWithSpecificConfigurationResponseDTO> page = carPurchaseOrderWithSpecificConfigurationService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "удаление заказа на машину со специальной конфигурацией",
            description = "мягкое удаление заказа на машину со специальной конфигурацией по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Заказ удалён из базы данных"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Void> deleteOrderWithSpecificConfiguration(@PathVariable UUID id){
        carPurchaseOrderWithSpecificConfigurationService.deleteOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "согласование заказа на машину со специальной конфигурацией администратором склада",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"согласовано с адсинимтратором склада\", а потом на \"оэидает оплаты\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ одобрен администратором склада"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/approveByWarehouseAdmin")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> approveByWarehouseAdmin(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.approveByWarehouseAdmin(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"оплачен\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"оплачен\", а потом на \"ожидает доставки машины\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ перешёл в состояние \"оплачен\""),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> payment(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.payment(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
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
        boolean result = carPurchaseOrderWithSpecificConfigurationService.readyForIssue(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"завершён\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"завершён\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ завершён"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> complete(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.complete(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"отменён\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"отменён\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ отменён"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Void> cancel(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationService.cancel(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

}
