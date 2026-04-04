package ru.tkachenko.application.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.tkachenko.businesslogic.services.TestDriveRequestService;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestRequestDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestResponseDTO;

import java.util.UUID;

@RestController
@RequestMapping("/test_drive_requests")
public class TestDriveRequestController {

    final private TestDriveRequestService testDriveRequestService;

    @Autowired
    public TestDriveRequestController(TestDriveRequestService testDriveRequestService){
        this.testDriveRequestService = testDriveRequestService;
    }

    @PostMapping
    public ResponseEntity<TestDriveRequestResponseDTO> createTestDriveRequest(@RequestBody TestDriveRequestRequestDTO testDriveRequestRequestDTO){
        TestDriveRequestResponseDTO testDriveCarResponseDTO = testDriveRequestService.add(testDriveRequestRequestDTO);
        return new ResponseEntity<>(testDriveCarResponseDTO, HttpStatus.CREATED);
    }

    @PostMapping("/car/{id}")
    public ResponseEntity<TestDriveCarResponseDTO> addCarToTestDriveList(@PathVariable UUID id){
        TestDriveCarResponseDTO testDriveCarResponseDTO = testDriveRequestService.addCarToTestDriveList(id);
        return new ResponseEntity<>(testDriveCarResponseDTO, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<TestDriveRequestResponseDTO>> getPageTestDriveRequests(Pageable pageable){
        Page<TestDriveRequestResponseDTO> page = testDriveRequestService.getAllRequests(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestDriveRequest(@PathVariable UUID id){
        testDriveRequestService.deleteTestDriveRequest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
