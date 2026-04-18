package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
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
    @PostMapping("/{id}/configuration_template")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> getConfigurationTemplate(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.startConfiguration(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "создание конфигурации",
            description = "создаёт конфигурацию в соответствии с запросом")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> createConfiguration(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.save(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "добавление деталей в конфигурацию",
            description = "добавление деталей в конфигурацию в соответствии с запросом")
    @PatchMapping("/details")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> addDetails(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.addDetailsToConfiguration(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение конфигурации",
            description = "получение конфигурации по её id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN', 'USER')")
    public ResponseEntity<ConfigurationResponseDTO> getConfiguration(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.getByID(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "удаление конфигурации",
            description = "мягкое удаление зконфигурации по указанному id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteConfiguration(@PathVariable UUID id){
        configurationService.deleteConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
