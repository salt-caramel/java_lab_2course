package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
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
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<CarPurchaseOrderInStockCoreResponseDTO> getOrderInStock(@PathVariable UUID id, ServletRequest servletRequest){
        CarPurchaseOrderInStockCoreResponseDTO carPurchaseOrderInStockCoreResponseDTO =
                carPurchaseOrderInStockService.getById(id);
        return new ResponseEntity<>(carPurchaseOrderInStockCoreResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение заказов на машины в наличии",
            description = "возвращает страницу заказов на машины в наличии в соответствии с запросом")
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<Page<CarPurchaseOrderInStockCoreResponseDTO>> viewAllOrdersInStock(Pageable pageable){
        Page<CarPurchaseOrderInStockCoreResponseDTO> page = carPurchaseOrderInStockService.getAll(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "удаление заказа на машину в наличии",
            description = "мягкое удаление заказа на машину в наличии по указанному id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Void> deleteOrderInStock(@PathVariable UUID id){
        carPurchaseOrderInStockService.deleteOrderInStock(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "согласование заказа на машину в наличии менеджером",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"согласовано с менеджером\", а затем \"ожидает оплаты\"")
    @PatchMapping("/{id}/approveByManager")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> approveByManager(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.approveByManager(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"оплачен\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"оплачен\"")
    @PatchMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> payment(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.payment(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"готов к выдаче\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"готов к выдаче\"")
    @PatchMapping("/{id}/readyForIssue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> readyForIssue(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.readyForIssue(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"завершён\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"завершён\"")
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> complete(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.complete(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Operation(summary = "установление статуса заказа на машину в наличии \"отменён\"",
            description = "Применяет попытку смены состояния заказа на машину в наличии на \"отменён\"")
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Void> cancel(@PathVariable UUID id){
        boolean result = carPurchaseOrderInStockService.cancel(id);
        if (result) return new ResponseEntity<>(HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }

}
