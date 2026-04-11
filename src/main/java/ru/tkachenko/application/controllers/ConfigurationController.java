package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PostMapping("/{id}/configuration_template")
    public ResponseEntity<ConfigurationResponseDTO> getConfigurationTemplate(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.startConfiguration(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ConfigurationResponseDTO> createConfiguration(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.save(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.CREATED);
    }

    @PatchMapping("/details")
    public ResponseEntity<ConfigurationResponseDTO> addDetails(@RequestBody ConfigurationRequestDTO configurationRequestDTO){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.addDetailsToConfiguration(configurationRequestDTO);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfigurationResponseDTO> getConfiguration(@PathVariable UUID id){
        ConfigurationResponseDTO configurationResponseDTO = configurationService.getByID(id);
        return new ResponseEntity<>(configurationResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDetail(@PathVariable UUID id){
        configurationService.deleteConfiguration(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
