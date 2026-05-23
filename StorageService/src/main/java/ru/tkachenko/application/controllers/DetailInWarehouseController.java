package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.DetailInWarehouseService;
import ru.tkachenko.dto.detail.DetailInWarehouseRequestDTO;
import ru.tkachenko.dto.detail.DetailInWarehouseResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/details")
public class DetailInWarehouseController {

    final private DetailInWarehouseService detailService;

    @Autowired
    public DetailInWarehouseController(DetailInWarehouseService detailService){
        this.detailService = detailService;
    }

    @Operation(summary = "добавление поддерживаемой модели к детали",
        description = "добавляет поддерживаемую модель(бренд+модель) к существующей детали, по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Соответствующая модель добавлена к списку"),
            @ApiResponse(responseCode = "404", description = "Детали с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/supported_models")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailInWarehouseResponseDTO> addCompetableModel(
            @PathVariable UUID id,
            @RequestParam String brand,
            @RequestParam String model){
        DetailInWarehouseResponseDTO detailInWarehouseResponseDTO = detailService.addCompetableModel(id, brand, model);
        return new ResponseEntity<>(detailInWarehouseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "создание детали",
            description = "создаёт деталь в соответствии с запросом и сохраняет в базу данных")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Деталь создана и добавлена в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailInWarehouseResponseDTO> createDetail(@RequestBody DetailInWarehouseRequestDTO detailInWarehouseRequestDTO){
        DetailInWarehouseResponseDTO detailInWarehouseResponseDTO = detailService.save(detailInWarehouseRequestDTO);
        return new ResponseEntity<>(detailInWarehouseResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "получение деталей",
            description = "получение определённого числа деталей, в соответствии с параметрами пагинации")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Страница деталей получена"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Page<DetailInWarehouseResponseDTO>> getPageDetails(Pageable pageable){
        Page<DetailInWarehouseResponseDTO> page = detailService.viewDetails(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "получение детали",
            description = "получение детали по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Нужная деталь получена"),
            @ApiResponse(responseCode = "404", description = "Детали с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailInWarehouseResponseDTO> getDetail(@PathVariable UUID id){
        DetailInWarehouseResponseDTO detailInWarehouseResponseDTO = detailService.viewDetail(id);
        return new ResponseEntity<>(detailInWarehouseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "удаление детали",
            description = "мягкое удаление детали из базы данных по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Деталь удалена из базы данных"),
            @ApiResponse(responseCode = "404", description = "Детали с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteDetail(@PathVariable @NotNull UUID id){
        detailService.deleteDetail(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    @Operation(summary = "добавление некторого числа деталей",
            description = "увеличивает число деталей в наличии для детали, которая уже зарегестрирована на складе")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Число деталей на складе увеличилось"),
            @ApiResponse(responseCode = "404", description = "Детали с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/{id}/{quantity}/remains")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailInWarehouseResponseDTO> addDetailsToWarehouse(@PathVariable @NotNull UUID id, @PathVariable @NotNull Integer quantity){
        DetailInWarehouseResponseDTO detailInWarehouseResponseDTO = detailService.addDetailsToWarehouse(id, quantity);
        return new ResponseEntity<>(detailInWarehouseResponseDTO, HttpStatus.OK);
    }
}


