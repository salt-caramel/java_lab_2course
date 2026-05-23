package ru.tkachenko.businesslogic.services;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import ru.tkachenko.application.AuthorizationException;
import ru.tkachenko.businesslogic.BadRequestException;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities.TestDriveRequest;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.cartotestdriverepositories.TestDriveCarJpaRepository;
import ru.tkachenko.dataaccess.repositories.requestforatestdriverepositories.TestDriveRequestJpaRepository;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestRequestDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestResponseDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.testdrivecar.TestDriveCarMapper;
import ru.tkachenko.mapper.testdriverequest.TestDriveRequestMapper;

import java.util.Collection;
import java.util.UUID;

@Service
@Transactional
public class TestDriveRequestService {
    final private TestDriveRequestJpaRepository testDriveRequestRepository;
    final private TestDriveCarJpaRepository testDriveCarRepository;
    final private CarInStockInOrderJpaRepository carInStockRepository;
    final private CarInOrderMapper carMapper;
    final private TestDriveCarMapper testDriveCarMapper;
    final private TestDriveRequestMapper testDriveRequestMapper;

    @Autowired
    public TestDriveRequestService(TestDriveRequestJpaRepository testDriveRequestRepository,
                                   TestDriveCarJpaRepository testDriveCarRepository,
                                   CarInStockInOrderJpaRepository carInStockRepository,
                                   TestDriveRequestMapper testDriveRequestMapper,
                                   CarInOrderMapper carMapper,
                                   TestDriveCarMapper testDriveCarMapper){
        this.testDriveRequestRepository = testDriveRequestRepository;
        this.testDriveCarRepository = testDriveCarRepository;
        this.carInStockRepository = carInStockRepository;
        this.testDriveCarMapper = testDriveCarMapper;
        this.carMapper = carMapper;
        this.testDriveRequestMapper = testDriveRequestMapper;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public TestDriveRequestResponseDTO add(TestDriveRequestRequestDTO testDriveRequestRequestDTO){

        TestDriveCarEntity testDriveCarEntity = testDriveCarRepository.findById(testDriveRequestRequestDTO.getCarInTestDriveId())
                .orElseThrow(()->new EntityNotFoundException("нет машины для тест-драйва с таким айди"));
        TestDriveCar testDriveCar = testDriveCarMapper.toDomain(testDriveCarEntity);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();

        UUID clientId;

        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))){
            if (testDriveRequestRequestDTO.getClientId() == null) {
                if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
                    clientId = UUID.fromString(jwt.getSubject());
                }else{
                    throw new BadRequestException("создание заявки на тест-драйв администратором без id клиента в запросе");
                }
            }
            else {
                clientId = testDriveRequestRequestDTO.getClientId();
            }
        }else{
            clientId = UUID.fromString(jwt.getSubject());
        }


        TestDriveRequest request = TestDriveRequest.builder()
                                    .clientId(clientId)
                                    .testDriveCar(testDriveCar)
                                    .dateAndTime(testDriveRequestRequestDTO.getDateAndTime())
                                    .build();
        TestDriveRequestEntity requestEntity = testDriveRequestMapper.toEntity(request);
        requestEntity = testDriveRequestRepository.save(requestEntity);
        request = testDriveRequestMapper.toDomain(requestEntity);
        return testDriveRequestMapper.toResponse(request);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public TestDriveCarResponseDTO addCarToTestDriveList(UUID carId){
        CarInStockInOrderEntity carInStock = carInStockRepository.findById(carId)
                        .orElseThrow(()->new EntityNotFoundException("нет машины в наличии с таким айди"));
        CarInOrder car = carMapper.toDomain(carInStock);
        TestDriveCar testDriveCar = TestDriveCar.builder()
                                        .carInStock(car)
                                        .build();
        TestDriveCarEntity testDriveCarEntity = testDriveCarMapper.toEntity(testDriveCar);
        testDriveCarEntity = testDriveCarRepository.save(testDriveCarEntity);
        testDriveCar = testDriveCarMapper.toDomain(testDriveCarEntity);

        return testDriveCarMapper.toResponse(testDriveCar);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public Page<TestDriveRequestResponseDTO> getAllRequests(Pageable pageable){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") ||
                                                                        a.getAuthority().equals("ROLE_MANAGER"))){
            return testDriveRequestRepository.findAll(pageable)
                    .map(testDriveRequestMapper::toDomain).map(testDriveRequestMapper::toResponse);
        }
        return testDriveRequestRepository.findAllByClientId(UUID.fromString(jwt.getSubject()), pageable)
                .map(testDriveRequestMapper::toDomain).map(testDriveRequestMapper::toResponse);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public TestDriveRequestResponseDTO getRequest(UUID id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        TestDriveRequestEntity entity;
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") ||
                a.getAuthority().equals("ROLE_MANAGER"))) {
            entity = testDriveRequestRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("нет заявки на тест-драйв с таким айди"));
        }else {
            UUID clientId = UUID.fromString(jwt.getSubject());
            entity = testDriveRequestRepository.findByIdAndClientId(id, clientId)
                    .orElseThrow(() -> new EntityNotFoundException("нет заявки на тест-драйв с таким айди"));
        }
        TestDriveRequest testDriveRequest = testDriveRequestMapper.toDomain(entity);
        return testDriveRequestMapper.toResponse(testDriveRequest);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public void deleteTestDriveRequest(UUID id){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();
        Jwt jwt = (Jwt) auth.getPrincipal();
        if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") ||
                a.getAuthority().equals("ROLE_MANAGER"))) {
                testDriveRequestRepository.deleteById(id);
        }

        UUID clientId = UUID.fromString(jwt.getSubject());

        long returnCode = testDriveRequestRepository.deleteByIdAndClientId(id, clientId);
        if (returnCode == 0){
            throw new AuthorizationException("Клиент не может удалить не свою заявку на тест драйв");
        }
    }

}
