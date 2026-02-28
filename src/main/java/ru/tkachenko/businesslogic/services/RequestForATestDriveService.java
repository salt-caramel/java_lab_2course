package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.requestsforatestdrive.RequestForATestDrive;
import ru.tkachenko.dataaccess.cartottestdriverepositories.CarToTestDriveRepository;
import ru.tkachenko.dataaccess.requestforatestdriverepositories.RequestForATestDriveRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

@AllArgsConstructor
public class RequestForATestDriveService {
    final RequestForATestDriveRepository requestForATestDriveRepository;
    final CarToTestDriveRepository carToTestDriveRepository;

    public RequestForATestDrive addRequestForATestDrive(UUID clientId, UUID carId, LocalDateTime dateTime){
        RequestForATestDrive request = new RequestForATestDrive(clientId, carId, dateTime);
        requestForATestDriveRepository.add(request);
        return request;
    }

    public void addCarToTestDriveList(UUID carId){
        carToTestDriveRepository.add(carId);
    }

    public void deleteCarToTestDriveList(UUID carId){
        carToTestDriveRepository.delete(carId);
    }

    public Collection<UUID> getAllRequests(){
        return carToTestDriveRepository.getAll();
    }


}
