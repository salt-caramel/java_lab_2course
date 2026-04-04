package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PatchMapping("/{id}/supported_models")
    public ResponseEntity<DetailResponseDTO> addCompetableModel(
            @PathVariable UUID id,
            @RequestParam String brand,
            @RequestParam String model){
        DetailResponseDTO detailResponseDTO = detailService.addCompetableModel(id, brand, model);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<DetailResponseDTO> createDetail(@RequestBody DetailRequestDTO detailRequestDTO){
        DetailResponseDTO detailResponseDTO = detailService.add(detailRequestDTO);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<DetailResponseDTO>> getPageDetails(Pageable pageable){
        Page<DetailResponseDTO> page = detailService.viewDetails(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetailResponseDTO> getDetail(@PathVariable UUID id){
        DetailResponseDTO detailResponseDTO = detailService.viewDetail(id);
        return new ResponseEntity<>(detailResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDetail(@PathVariable UUID id){
        detailService.deleteDetail(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}


