package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.DetailService;
import ru.tkachenko.dto.details.DetailRequestDTO;
import ru.tkachenko.dto.details.DetailResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/details")
public class DetailController {

    final private DetailService detailService;

    @Autowired
    public DetailController(DetailService detailService){
        this.detailService = detailService;
    }

    @Operation(summary = "добавление поддерживаемой модели к детали",
        description = "добавляет поддерживаемую модель(бренд+модель) к существующей детали, по указанному id")
    @PatchMapping("/{id}/supported_models")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailResponseDTO> addCompetableModel(
            @PathVariable UUID id,
            @RequestParam String brand,
            @RequestParam String model){
        DetailResponseDTO detailResponseDTO = detailService.addCompetableModel(id, brand, model);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "создание детали",
            description = "создаёт деталь в соответствии с запросом и сохраняет в базу данных")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailResponseDTO> createDetail(@RequestBody DetailRequestDTO detailRequestDTO){
        DetailResponseDTO detailResponseDTO = detailService.add(detailRequestDTO);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.CREATED);
    }


    @Operation(summary = "получение деталей",
            description = "получение определённого числа деталей, в соответствии с параметрами пагинации")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Page<DetailResponseDTO>> getPageDetails(Pageable pageable){
        Page<DetailResponseDTO> page = detailService.viewDetails(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "получение детали",
            description = "получение детали по её id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<DetailResponseDTO> getDetail(@PathVariable UUID id){
        DetailResponseDTO detailResponseDTO = detailService.viewDetail(id);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.OK);
    }


    @Operation(summary = "удаление детали",
            description = "мягкое удаление детали из базы данных по указанному id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_ADMIN')")
    public ResponseEntity<Void> deleteDetail(@PathVariable UUID id){
        detailService.deleteDetail(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}


