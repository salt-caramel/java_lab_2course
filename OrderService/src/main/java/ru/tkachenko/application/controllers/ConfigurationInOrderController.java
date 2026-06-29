package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.ConfigurationInOrderService;
import ru.tkachenko.dto.configuration.ConfigurationInOrderRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/configurations")
public class ConfigurationInOrderController {

    final private ConfigurationInOrderService configurationInOrderService;

    @Autowired
    public ConfigurationInOrderController(ConfigurationInOrderService configurationInOrderService){
        this.configurationInOrderService = configurationInOrderService;
    }

    @Operation(summary = "получение шаблона конфигурации машины в наличии",
            description = "возвращает новую конфигурацию машины, идентичную, находящейся в наличии, по указанному id для дальнейшего создания специализированной конфигурации")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Конфигурация для создания специальной конфигурации получена"),
            @ApiResponse(responseCode = "404", description = "Машины в наличии с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping("/{id}/configuration_template")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ConfigurationInOrderResponseDTO> getConfigurationTemplate(@PathVariable UUID id){
        ConfigurationInOrderResponseDTO configurationInOrderResponseDTO = configurationInOrderService.startConfiguration(id);
        return new ResponseEntity<>(configurationInOrderResponseDTO, HttpStatus.OK);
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
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ConfigurationInOrderResponseDTO> addDetails(@RequestBody ConfigurationInOrderRequestDTO configurationInOrderRequestDTO){
        ConfigurationInOrderResponseDTO configurationInOrderResponseDTO = configurationInOrderService.addDetailsToConfiguration(configurationInOrderRequestDTO);
        return new ResponseEntity<>(configurationInOrderResponseDTO, HttpStatus.OK);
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
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ConfigurationInOrderResponseDTO> getConfiguration(@PathVariable UUID id){
        ConfigurationInOrderResponseDTO configurationInOrderResponseDTO = configurationInOrderService.getByID(id);
        return new ResponseEntity<>(configurationInOrderResponseDTO, HttpStatus.OK);
    }


}
