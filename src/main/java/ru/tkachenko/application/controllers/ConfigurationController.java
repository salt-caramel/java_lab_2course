package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.ConfigurationService;
import ru.tkachenko.dto.configuration.ConfigurationRequestDTO;
import ru.tkachenko.dto.configuration.ConfigurationResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/configurations")
public class ConfigurationController {

    final private ConfigurationService configurationService;

    @Autowired
    public ConfigurationController(ConfigurationService configurationService){
        this.configurationService = configurationService;
    }

    @Operation(summary = "получение конфигурации машины в наличии",
            description = "возвращает конфигурацию машины, находящейся в наличии, по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Конфигурация для создания специальной конфигурации получена"),
            @ApiResponse(responseCode = "404", description = "Машины в наличии с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping("/{id}/configuration_template")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> getConfigurationTemplate(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.startConfiguration(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "создание конфигурации",
            description = "создаёт конфигурацию в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Конфигруация создана и добавлена в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> createConfiguration(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.save(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.CREATED);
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
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> addDetails(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.addDetailsToConfiguration(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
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
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> getConfiguration(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.getByID(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "удаление конфигурации",
            description = "мягкое удаление зконфигурации по указанному id")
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
