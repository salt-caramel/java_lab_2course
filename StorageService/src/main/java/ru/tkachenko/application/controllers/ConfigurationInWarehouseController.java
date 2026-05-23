package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.ConfigurationInWarehouseService;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationInWarehouseResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/configurations")
public class ConfigurationInWarehouseController {

    final private ConfigurationInWarehouseService configurationService;

    @Autowired
    public ConfigurationInWarehouseController(ConfigurationInWarehouseService configurationService){
        this.configurationService = configurationService;
    }

    @Operation(summary = "создание конфигурации",
            description = "создаёт конфигурацию в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Конфигруация создана и добавлена в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<ConfigurationInWarehouseResponseDTO> createConfiguration(@RequestBody ConfigurationInWarehouseRequestDTO configurationInWarehouseRequestDTO){
        ConfigurationInWarehouseResponseDTO configurationInWarehouseResponseDTO = configurationService.save(configurationInWarehouseRequestDTO);
        return new ResponseEntity<>(configurationInWarehouseResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "добавление деталей в конфигурацию",
            description = "добавление деталей в конфигурацию в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Деталь добавлена в конфигурацию"),
            @ApiResponse(responseCode = "404", description = "конфигурации с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PatchMapping("/details")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<ConfigurationInWarehouseResponseDTO> addDetails(@RequestBody ConfigurationInWarehouseRequestDTO configurationInWarehouseRequestDTO){
        ConfigurationInWarehouseResponseDTO configurationInWarehouseResponseDTO = configurationService.addDetailsToConfiguration(configurationInWarehouseRequestDTO);
        return new ResponseEntity<>(configurationInWarehouseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение конфигурации",
            description = "получение конфигурации по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Конфигурация получена"),
            @ApiResponse(responseCode = "404", description = "Конфигурации с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<ConfigurationInWarehouseResponseDTO> getConfiguration(@PathVariable UUID id){
        ConfigurationInWarehouseResponseDTO configurationInWarehouseResponseDTO = configurationService.getByID(id);
        return new ResponseEntity<>(configurationInWarehouseResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "удаление конфигурации",
            description = "мягкое удаление конфигурации по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Конфигурация удалена из базы данных"),
            @ApiResponse(responseCode = "404", description = "Конфигурации с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteConfiguration(@PathVariable UUID id){
        configurationService.deleteConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
