package ru.tkachenko.businesslogic.services;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.cars.entitites.Car;
import ru.tkachenko.businesslogic.domain.clients.entities.Client;
import ru.tkachenko.businesslogic.domain.requestsforatestdrive.entities.TestDriveRequest;
import ru.tkachenko.businesslogic.domain.testdrivecars.TestDriveCar;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;
import ru.tkachenko.dataaccess.entities.client.ClientEntity;
import ru.tkachenko.dataaccess.entities.testdrivecar.TestDriveCarEntity;
import ru.tkachenko.dataaccess.entities.testdriverequests.TestDriveRequestEntity;
import ru.tkachenko.dataaccess.repositories.EntityNotFoundException;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockJpaRepository;
import ru.tkachenko.dataaccess.repositories.cartottestdriverepositories.TestDriveCarJpaRepository;
import ru.tkachenko.dataaccess.repositories.clientrepositories.ClientJpaRepository;
import ru.tkachenko.dataaccess.repositories.requestforatestdriverepositories.TestDriveRequestJpaRepository;
import ru.tkachenko.dto.testdrivecar.TestDriveCarResponseDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestRequestDTO;
import ru.tkachenko.dto.testdriverequest.TestDriveRequestResponseDTO;
import ru.tkachenko.mapper.car.CarMapper;
import ru.tkachenko.mapper.client.ClientMapper;
import ru.tkachenko.mapper.testdrivecar.TestDriveCarMapper;
import ru.tkachenko.mapper.testdriverequest.TestDriveRequestMapper;

import java.util.UUID;

@Service
@Transactional
public class TestDriveRequestService {
    final private TestDriveRequestJpaRepository testDriveRequestRepository;
    final private TestDriveCarJpaRepository testDriveCarRepository;
    final private CarInStockJpaRepository carInStockRepository;
    final private ClientJpaRepository clientRepository;

    final private ClientMapper clientMapper;
    final private CarMapper carMapper;
    final private TestDriveCarMapper testDriveCarMapper;
    final private TestDriveRequestMapper testDriveRequestMapper;

    @Autowired
    public TestDriveRequestService(TestDriveRequestJpaRepository testDriveRequestRepository,
                                   TestDriveCarJpaRepository testDriveCarRepository,
                                   CarInStockJpaRepository carInStockRepository,
                                   TestDriveRequestMapper testDriveRequestMapper,
                                   ClientMapper clientMapper,
                                   CarMapper carMapper,
                                   TestDriveCarMapper testDriveCarMapper,
                                   ClientJpaRepository clientRepository){
        this.testDriveRequestRepository = testDriveRequestRepository;
        this.testDriveCarRepository = testDriveCarRepository;
        this.carInStockRepository = carInStockRepository;
        this.clientMapper = clientMapper;
        this.testDriveCarMapper = testDriveCarMapper;
        this.carMapper = carMapper;
        this.testDriveRequestMapper = testDriveRequestMapper;
        this.clientRepository = clientRepository;
    }

    public TestDriveRequestResponseDTO add(TestDriveRequestRequestDTO testDriveRequestRequestDTO){
        ClientEntity clientEntity = clientRepository.findById(testDriveRequestRequestDTO.getClientId())
                .orElseThrow(()->new EntityNotFoundException("нет клиента с таким айди"));
        Client client = clientMapper.toDomain(clientEntity);

        TestDriveCarEntity testDriveCarEntity = testDriveCarRepository.findById(testDriveRequestRequestDTO.getCarInTestDriveId())
                .orElseThrow(()->new EntityNotFoundException("нет машины для тест-драйва с таким айди"));
        TestDriveCar testDriveCar = testDriveCarMapper.toDomain(testDriveCarEntity);

        TestDriveRequest request = TestDriveRequest.builder()
                                    .client(client)
                                    .testDriveCar(testDriveCar)
                                    .dateAndTime(testDriveRequestRequestDTO.getDateAndTime())
                                    .build();
        TestDriveRequestEntity requestEntity = testDriveRequestMapper.toEntity(request);
        requestEntity = testDriveRequestRepository.save(requestEntity);
        request = testDriveRequestMapper.toDomain(requestEntity);
        return testDriveRequestMapper.toResponse(request);
    }

    public TestDriveCarResponseDTO addCarToTestDriveList(UUID carId){
        CarInStockEntity carInStock = carInStockRepository.findById(carId)
                        .orElseThrow(()->new EntityNotFoundException("нет машины в наличии с таким айди"));
        Car car = carMapper.toDomain(carInStock);
        TestDriveCar testDriveCar = TestDriveCar.builder()
                                        .car(car)
                                        .build();
        TestDriveCarEntity testDriveCarEntity = testDriveCarMapper.toEntity(testDriveCar);
        testDriveCarEntity = testDriveCarRepository.save(testDriveCarEntity);
        testDriveCar = testDriveCarMapper.toDomain(testDriveCarEntity);

        return testDriveCarMapper.toResponse(testDriveCar);
    }


    public Page<TestDriveRequestResponseDTO> getAllRequests(Pageable pageable){
        return testDriveRequestRepository.findAll(pageable)
                .map(testDriveRequestMapper::toDomain).map(testDriveRequestMapper::toResponse);
    }

    public void deleteTestDriveRequest(UUID id){
        testDriveRequestRepository.deleteById(id);
    }

}
