package ru.tkachenko.application.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @Operation(summary = "создание заявки на тест-драйв",
            description = "создаёт заявку на тест-драйв в соответствии с запросом и сохраняет в базу данных")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Заявка на тест-драйв оформлена и добавлена в базу данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<TestDriveRequestResponseDTO> createTestDriveRequest(@RequestBody TestDriveRequestRequestDTO testDriveRequestRequestDTO){
        TestDriveRequestResponseDTO testDriveCarResponseDTO = testDriveRequestService.add(testDriveRequestRequestDTO);
        return new ResponseEntity<>(testDriveCarResponseDTO, HttpStatus.CREATED);
    }

    @Operation(summary = "добавление машины в лист машин для тест-драйва",
            description = "добавляет машину в наличии по указанному id в лист машин для тест-драйва")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Машина в наличии добавлена в список машин для тест-драйва"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @PostMapping("/car/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<TestDriveCarResponseDTO> addCarToTestDriveList(@PathVariable UUID id){
        TestDriveCarResponseDTO testDriveCarResponseDTO = testDriveRequestService.addCarToTestDriveList(id);
        return new ResponseEntity<>(testDriveCarResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "получение машин, доступных для тест-драйва",
            description = "возвращает страницу машин, доступных для тест-драйва, в соответствии с запросом")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Страница заявок на тест-драйв получена"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Page<TestDriveRequestResponseDTO>> getPageTestDriveRequests(Pageable pageable){
        Page<TestDriveRequestResponseDTO> page = testDriveRequestService.getAllRequests(pageable);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Operation(summary = "получение заявки на тест-драйв",
            description = "получение заявки на тест-драйв по её id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Заявка на тест-драйв получена"),
            @ApiResponse(responseCode = "404", description = "Заявки на тест-драйв с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<TestDriveRequestResponseDTO> getTestDriveRequest(@PathVariable UUID id){
        TestDriveRequestResponseDTO testDriveRequestResponseDTO = testDriveRequestService.getRequest(id);
        return new ResponseEntity<>(testDriveRequestResponseDTO, HttpStatus.OK);
    }

    @Operation(summary = "удаление машины из листа для тест-драйва",
            description = "мягкое удаление машины из листа для тест-драйва по указанному id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Заявка на тест-драйв оудалена из базы данных"),
            @ApiResponse(responseCode = "404", description = "Заявки на тест-драйв с указанным id нет в базе данных"),
            @ApiResponse(responseCode = "401", description = "Вы не авторизованы или jwt токен просрочен"),
            @ApiResponse(responseCode = "403", description = "У вас не хватает прав доступа для данного метода")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Void> deleteTestDriveRequest(@PathVariable UUID id){
        testDriveRequestService.deleteTestDriveRequest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
