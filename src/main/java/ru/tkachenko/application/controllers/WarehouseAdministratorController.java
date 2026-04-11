package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.WarehouseAdministratorService;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorRequestDTO;
import ru.tkachenko.dto.warehouseadministrator.WarehouseAdministratorResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/warehouse_administrators")
public class WarehouseAdministratorController {

    final private WarehouseAdministratorService warehouseAdministratorService;

    @Autowired
    public WarehouseAdministratorController(WarehouseAdministratorService warehouseAdministratorService){
        this.warehouseAdministratorService = warehouseAdministratorService;
    }

    @PostMapping
    public ResponseEntity<WarehouseAdministratorResponseDTO> createWarehouseAdministrator(@RequestBody WarehouseAdministratorRequestDTO warehouseAdministratorRequestDTO){
        WarehouseAdministratorResponseDTO warehouseAdministratorResponseDTO =
                warehouseAdministratorService.save(warehouseAdministratorRequestDTO);
        return new ResponseEntity<>(warehouseAdministratorResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouseAdministrator(@PathVariable UUID id){
        warehouseAdministratorService.deleteWarehouseAdministrator(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
