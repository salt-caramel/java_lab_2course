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
import ru.tkachenko.businesslogic.services.CarPurchaseOrderWithSpecificConfigurationInOrderService;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO;
import ru.tkachenko.dto.carpurchaseorderwithspecificconfiguration.CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/orders_with_specific_configuration")
public class CarPurchaseOrderWithSpecificConfigurationInOrderController {

    private final CarPurchaseOrderWithSpecificConfigurationInOrderService carPurchaseOrderWithSpecificConfigurationInOrderService;

    @Autowired
    public CarPurchaseOrderWithSpecificConfigurationInOrderController(
            CarPurchaseOrderWithSpecificConfigurationInOrderService carPurchaseOrderWithSpecificConfigurationInOrderService){
        this.carPurchaseOrderWithSpecificConfigurationInOrderService = carPurchaseOrderWithSpecificConfigurationInOrderService;
    }

    @Operation(summary = "создание заказа на машину со специальной конфигурацией",
            description = "создаёт заказ на машину со специальной конфигурацией в соответствии с запросом и сохраняет в базу данных. Устанавливает заказу статутс \"оформлен\" и отправляет запрос на резерв деталей в сервис склада")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Заказ создан и добавлен в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO> createOrderWithSpecificConfiguration(
            @RequestBody CarPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO){
        CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO carPurchaseOrderWithSpecificConfigurationInOrderResponseDTO =
                carPurchaseOrderWithSpecificConfigurationInOrderService.add(carPurchaseOrderWithSpecificConfigurationInOrderCoreRequestDTO);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationInOrderResponseDTO, HttpStatus.CREATED);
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
    public ResponseEntity<CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO> getOrderWithSpecificConfiguration(@PathVariable UUID id){
        CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO carPurchaseOrderWithSpecificConfigurationInOrderResponseDTO =
                carPurchaseOrderWithSpecificConfigurationInOrderService.getCarPurchaseOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(carPurchaseOrderWithSpecificConfigurationInOrderResponseDTO, HttpStatus.OK);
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
    public ResponseEntity<Page<CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<CarPurchaseOrderWithSpecificConfigurationInOrderResponseDTO> page = carPurchaseOrderWithSpecificConfigurationInOrderService.getAll(pageable);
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
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteOrderWithSpecificConfiguration(@PathVariable UUID id){
        carPurchaseOrderWithSpecificConfigurationInOrderService.deleteOrderWithSpecificConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"ожидает оплаты\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"ожидает оплаты\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ перешёл в состояние \"ожидает оплаты\""),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/wayting_for_payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> readyForPayment(@PathVariable UUID id){
        boolean result = carPurchaseOrderWithSpecificConfigurationInOrderService.awaitForPayment(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину со специальной конфигурацией \"оплачен\"",
            description = "Применяет попытку смены состояния заказа на машину со специальной конфигурацией на \"оплачен\" и отправляет запрос на склад для вывода деталей из резерва")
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
        boolean result = carPurchaseOrderWithSpecificConfigurationInOrderService.payment(id);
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
        boolean result = carPurchaseOrderWithSpecificConfigurationInOrderService.complete(id);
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
        boolean result = carPurchaseOrderWithSpecificConfigurationInOrderService.cancel(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

}
