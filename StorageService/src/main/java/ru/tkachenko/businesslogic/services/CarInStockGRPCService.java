package ru.tkachenko.businesslogic.services;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.proto.generatedfiles.*;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;

import java.util.List;
import java.util.UUID;

@Slf4j
@GrpcService
@Transactional
public class CarInStockGRPCService extends CarInStockFromWarehouseServiceGrpc.CarInStockFromWarehouseServiceImplBase {

    final private CarInStockInWarehouseJpaRepository carInStockRepository;
    final private CarInWarehouseMapper carInWarehouseMapper;

    @Autowired
    public CarInStockGRPCService(CarInStockInWarehouseJpaRepository carInStockRepository,
                                 CarInWarehouseMapper carInWarehouseMapper){
        this.carInStockRepository = carInStockRepository;
        this.carInWarehouseMapper = carInWarehouseMapper;
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public void getCarById(GetCarWithIdRequest request, StreamObserver<CarResponse> responseObserver) {

       log.info("обработа запроса на поиск машины на сервие склада по grpc с id {} началась", request.getId());

        UUID carId = UUID.fromString(request.getId());
        CarInStockInWarehouseEntity carEntity;
        try {
            carEntity = carInStockRepository.findById(carId)
                    .orElseThrow(()->new EntityNotFoundException("нет машины с таким айди в наличии"));
        }catch (EntityNotFoundException e){
            log.error("машины с id {} при обработке запроса по grpc на сервере склада не неайдено", request.getId());
            responseObserver.onError(Status.DATA_LOSS.withDescription("машины в наличии с таким айди не найдено").asRuntimeException());
            return;
        }
        CarInWarehouse car = carInWarehouseMapper.toDomain(carEntity);
        CarResponse carResponse = carInWarehouseMapper.toGrpcResponse(car);
        log.info("обработа запроса на поиск машины на сервие склада по grpc с id {} прошла успешно", request.getId());
        responseObserver.onNext(carResponse);
        responseObserver.onCompleted();

    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public void getCarsByPageable(GetCarsWithPageableRequest request, StreamObserver<CarsResponse> responseObserver) {
        log.info("обработа запроса на поиск машин на сервие склада по grpc началась");
        Pageable pageable = PageRequest.of(request.getPageNumber(), request.getPageSize());
        List<CarResponse> carsResponseList = carInStockRepository
                .findByRemainsGreaterThan(0, pageable)
                .map(carInWarehouseMapper::toDomain)
                .map(carInWarehouseMapper::toGrpcResponse).toList();

        CarsResponse carsResponse = carInWarehouseMapper.listToGrpcResponse(carsResponseList);
        log.info("обработа запроса на поиск машин на сервие склада по grpc закончилась успешно");
        responseObserver.onNext(carsResponse);
        responseObserver.onCompleted();

    }
}
