package ru.tkachenko.grpc;

import io.grpc.*;
import io.grpc.stub.MetadataUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInWarehouse;
import ru.tkachenko.businesslogic.domain.configuration.services.ConfigurationInWarehouseBuilder;
import ru.tkachenko.businesslogic.domain.detail.entities.DetailInWarehouse;
import ru.tkachenko.businesslogic.domain.detail.services.*;
import ru.tkachenko.businesslogic.proto.generatedfiles.*;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInWarehouseJpaRepository;
import ru.tkachenko.dataaccess.repositories.detail.DetailInWarehouseJpaRepository;
import ru.tkachenko.mapper.car.CarInWarehouseMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInWarehouseMapper;
import ru.tkachenko.mapper.detail.DetailInWarehouseMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("integrationTest")
public class StorageGrpcIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    @MockitoSpyBean
    private CarInStockInWarehouseJpaRepository carRepository;
    @Autowired
    private DetailInWarehouseJpaRepository detailsRepository;
    @Autowired
    private ConfigurationInWarehouseJpaRepository configurationRepository;
    @Autowired
    private CarInWarehouseMapper carInWarehouseMapper;
    @Autowired
    private DetailInWarehouseMapper detailInWarehouseMapper;
    @Autowired
    private ConfigurationInWarehouseMapper configurationInWarehouseMapper;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private CarInWarehouse car;

    private static ManagedChannel channel;

    private static CarInStockFromWarehouseServiceGrpc
            .CarInStockFromWarehouseServiceBlockingStub stub;


    private DetailInWarehouse wheels;
    private DetailInWarehouse transmission;
    private DetailInWarehouse interior;
    private DetailInWarehouse rudder;
    private ConfigurationInWarehouse configuration;


    @BeforeAll
    static void beforeAll() {

        channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        Metadata metadata = new Metadata();

        Metadata.Key<String> authKey =
                Metadata.Key.of(
                        "Authorization",
                        Metadata.ASCII_STRING_MARSHALLER
                );

        metadata.put(authKey, "Bearer test");

        ClientInterceptor interceptor =
                MetadataUtils.newAttachHeadersInterceptor(metadata);

        stub = CarInStockFromWarehouseServiceGrpc
                .newBlockingStub(channel)
                .withInterceptors(interceptor);

    }

    @BeforeEach
    void security(){

        carRepository.deleteAll();
        configurationRepository.deleteAll();
        detailsRepository.deleteAll();

        wheels = new DetailInWarehouseBuilder(new WheelsInWarehouseFactory())
                .withVariant("19 M-Sport")
                .withPrice(new Price(new BigDecimal("95000")))
                .withModel("BMW", "320i")
                .withModel("BMW", "330i")
                .build();

        transmission = new DetailInWarehouseBuilder(new TransmissionInWarehouseFactory())
                .withVariant("Автоматическая 8AT")
                .withPrice(new Price(new BigDecimal(0)))
                .withModel("BMW", "320i")
                .build();

        interior = new DetailInWarehouseBuilder(new InteriorInWarehouseFactory())
                .withVariant("1Кожаный Dakota")
                .withPrice(new Price(new BigDecimal("110000")))
                .withModel("BMW", "320i")
                .build();

        rudder = new DetailInWarehouseBuilder(new RudderInWarehouseFactory())
                .withVariant("M-Sport с подогревом")
                .withPrice(new Price(new BigDecimal("25000")))
                .withModel("BMW", "320i")
                .build();

        configuration = new ConfigurationInWarehouseBuilder()
                .withId(UUID.randomUUID())
                .withDetail(wheels)
                .withDetail(interior)
                .withDetail(transmission)
                .withDetail(rudder)
                .build();

        car = CarInWarehouse
                .builder()
                .price(new Price(new BigDecimal("222222")))
                .brand("BMW")
                .model("320i")
                .bodywork("седан")
                .fuelType("бензин")
                .enginePower(new EnginePower(222))
                .engineCapacity(new EngineCapacity(1.5))
                .gearShiftBox("автомат")
                .vehicleDrive("полный")
                .color("чёрный")
                .baseConfiguration(configuration)
                .remains(10)
                .reserve(0)
                .build();

        Jwt jwt = Jwt.withTokenValue("test")
                .header("alg", "none")
                .subject("test")
                .claim("scope", "ROLE_USER")
                .expiresAt(Instant.now().plusSeconds(60))
                .build();

        Mockito.when(jwtDecoder.decode("test")).thenReturn(jwt);

    }

    @AfterAll
    static void afterAll(){
        channel.shutdown();
    }

    @Test
    void shouldReturnCarById(){

        detailsRepository.save(detailInWarehouseMapper.toEntity(wheels));
        detailsRepository.save(detailInWarehouseMapper.toEntity(transmission));
        detailsRepository.save(detailInWarehouseMapper.toEntity(interior));
        detailsRepository.save(detailInWarehouseMapper.toEntity(rudder));
        configurationRepository.save(configurationInWarehouseMapper.toEntity(configuration));
        CarInStockInWarehouseEntity entity = carRepository.save(carInWarehouseMapper.toEntity(car));

        GetCarWithIdRequest request =
                GetCarWithIdRequest.newBuilder()
                        .setId(entity.getId().toString())
                        .build();

        CarResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS).getCarById(request);

        assertEquals(
                entity.getId().toString(),
                response.getId()
        );
    }

    @Test
    void shouldReturnNotFound(){

        GetCarWithIdRequest request =
                GetCarWithIdRequest.newBuilder()
                        .setId(UUID.randomUUID().toString())
                        .build();

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                ()->{stub.withDeadlineAfter(5, TimeUnit.SECONDS).getCarById(request);});
        assertEquals(Status.Code.DATA_LOSS, exception.getStatus().getCode());
        assertEquals("машины в наличии с таким айди не найдено", exception.getStatus().getDescription());
    }

    @Test
    void shouldReturnCarsByPageable(){

        detailsRepository.save(detailInWarehouseMapper.toEntity(wheels));
        detailsRepository.save(detailInWarehouseMapper.toEntity(transmission));
        detailsRepository.save(detailInWarehouseMapper.toEntity(interior));
        detailsRepository.save(detailInWarehouseMapper.toEntity(rudder));
        configurationRepository.save(configurationInWarehouseMapper.toEntity(configuration));

        List<String> ids = new ArrayList<>();
        for(int i = 0; i < 10; ++i){
            ids.add(carRepository.save(carInWarehouseMapper.toEntity(car)).getId().toString());
        }

        GetCarsWithPageableRequest request = GetCarsWithPageableRequest.newBuilder()
                .setPageSize(10)
                .setPageNumber(0)
                .build();

        CarsResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS).getCarsByPageable(request);
        List<CarResponse> responces = response.getCarsList();

        assertEquals(10, responces.size());

        for(CarResponse car : responces){
            assertTrue(ids.contains(car.getId()));
        }

    }

    @Test
    void shouldThrowTimeoutExceptionWhenDeadlineExceed(){
        detailsRepository.save(detailInWarehouseMapper.toEntity(wheels));
        detailsRepository.save(detailInWarehouseMapper.toEntity(transmission));
        detailsRepository.save(detailInWarehouseMapper.toEntity(interior));
        detailsRepository.save(detailInWarehouseMapper.toEntity(rudder));
        configurationRepository.save(configurationInWarehouseMapper.toEntity(configuration));
        CarInStockInWarehouseEntity entity = carRepository.save(carInWarehouseMapper.toEntity(car));

        GetCarWithIdRequest request =
                GetCarWithIdRequest.newBuilder()
                        .setId(entity.getId().toString())
                        .build();

        Mockito.doAnswer(invocationOnMock -> {
            Thread.sleep(2000);
            return invocationOnMock.callRealMethod();
        }).when(carRepository).findById(entity.getId());

        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, ()->{
            stub.withDeadlineAfter(500, TimeUnit.MILLISECONDS).getCarById(request);
        });

        assertEquals(Status.Code.DEADLINE_EXCEEDED, exception.getStatus().getCode());

        Mockito.reset(carRepository);

    }


}
