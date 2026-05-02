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


    @Operation(summary = "создание заказа на машину в наличии",
            description = "создаёт заказ на машину в наличии в соответствии с запросом и сохраняет в базу данных")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Заказ на машину создан и добавлен а базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CarPurchaseOrderInStockCoreResponseDTO> createOrderInStock(
            @RequestBody CarPurchaseOrderInStockCoreRequestDTO carPurchaseOrderInStockCoreRequestDTO){
        CarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreResponseDTO =
                carPurchaseOrderInStockService.add(carPurchaseOrderInStockCoreRequestDTO);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "получение заказа на машину в наличии",
            description = "получение заказа на машину в наличии по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ на машину получен"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CarPurchaseOrderInStockCoreResponseDTO> getOrderInStock(@PathVariable UUID id, ServletRequest servletRequest){
        CarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreResponseDTO =
                carPurchaseOrderInStockService.getById(id);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение заказов на машины в наличии",
            description = "возвращает страницу заказов на машины в наличии в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список заказов на машину в наличии получен"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Page<CarPurchaseOrderInStockCoreResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<CarPurchaseOrderInStockCoreResponseDTO> page = carPurchaseOrderInStockService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "удаление заказа на машину в наличии",
            description = "мягкое удаление заказа на машину в наличии по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Заказ на машину удалён из базы данных"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Void> deleteOrderInStock(@PathVariable UUID id){
        carPurchaseOrderInStockService.deleteOrderInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "согласование заказа на машину в наличии менеджером",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"согласовано с менеджером\", а затем \"ожидает оплаты\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ одобрен менеджером"),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/approveByManager")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> approveByManager(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.approveByManager(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"оплачен\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"оплачен\"")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заказ получил статус \"оплачен\""),
            @ApiResponse(responseCode = "404", description = "Заказа на машину с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "405", description = "Из состояния, в котором сейчас находится заказ, нельзя перейти в требуемое состояние"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> payment(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.payment(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"готов к выдаче\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"готов к выдаче\"")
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
        boolean result = carPurchaseOrderInStockService.readyForIssue(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"завершён\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"завершён\"")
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
        boolean result = carPurchaseOrderInStockService.complete(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"отменён\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"отменён\"")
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
        boolean result = carPurchaseOrderInStockService.cancel(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

}
