package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.ClientService;
import ru.tkachenko.businesslogic.services.SystemAdministratorService;
import ru.tkachenko.dto.client.ClientRequestDTO;
import ru.tkachenko.dto.client.ClientResponseDTO;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorRequestDTO;
import ru.tkachenko.dto.systemadministrator.SystemAdministratorResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/system_administrators")
public class SystemAdministratorController {

    final private SystemAdministratorService systemAdministratorService;

    @Autowired
    public SystemAdministratorController(SystemAdministratorService systemAdministratorService){
        this.systemAdministratorService = systemAdministratorService;
    }

    @PostMapping
    public ResponseEntity<SystemAdministratorResponseDTO> createSystemAdministrator(@RequestBody SystemAdministratorRequestDTO systemAdministratorRequestDTO){
        SystemAdministratorResponseDTO systemAdministratorResponseDTO = systemAdministratorService.save(systemAdministratorRequestDTO);
        return new ResponseEntity<>(systemAdministratorResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSystemAdministrator(@PathVariable UUID id){
        systemAdministratorService.deleteSystemAdministrator(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
