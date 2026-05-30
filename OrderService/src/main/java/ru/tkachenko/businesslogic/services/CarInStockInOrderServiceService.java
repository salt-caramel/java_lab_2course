package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.grpc.*;
import io.grpc.stub.MetadataUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;
import ru.tkachenko.businesslogic.MyGrpcException;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockAddEvent;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockDeleteEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.businesslogic.proto.generatedfiles.*;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInOrderJpaRepository;
import ru.tkachenko.dto.car.CarResponseInOrderDTO;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class CarInStockInOrderServiceService {

    final private CarInStockInOrderJpaRepository carInStockRepository;
    final private ConfigurationInOrderJpaRepository carConfigurationRepository;
    final private EventConsumerService eventConsumerService;

    final private CarInOrderMapper carInOrderMapper;
    final private ConfigurationInOrderMapper configurationMapper;

    final private ObjectMapper objectMapper;

    final private ManagedChannel channel;
    private CarInStockFromWarehouseServiceGrpc.CarInStockFromWarehouseServiceBlockingStub stub;

    @Autowired
    public CarInStockInOrderServiceService(CarInStockInOrderJpaRepository carInStockRepository,
                                           ConfigurationInOrderJpaRepository carConfigurationRepository,
                                           CarInOrderMapper carInOrderMapper,
                                           ConfigurationInOrderMapper configurationMapper,
                                           ObjectMapper objectMapper,
                                           EventConsumerService eventConsumerService,
                                           ManagedChannel channel){
        this.carInStockRepository = carInStockRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carInOrderMapper = carInOrderMapper;
        this.configurationMapper = configurationMapper;
        this.objectMapper = objectMapper;
        this.eventConsumerService = eventConsumerService;
        this.channel = channel;

    }

    @RabbitListener(queues = RabbitConfig.CAR_IN_STOCK_QUEUE)
    public void rabbitListener(String json) {
        JsonNode obj;
        String subtype;
        log.info("Событие получено из очереди с машинами в наличии");
        try {
            obj = objectMapper.readTree(json);
            subtype = obj.get("subtype").asText();
        } catch (Exception exception) {
            throw new MyMessageException("событие не получилось сериализовать: " + exception.getMessage());
        }

        String eventIdAsString = obj.get("id").asText();
        UUID eventId = UUID.fromString(eventIdAsString);

        MDC.put("event.id", eventIdAsString);

        if (eventConsumerService.eventIsExists(eventId)) {
            log.info("событие уже было обработано ранее");
            MDC.clear();
            return;
        }

        eventConsumerService.registerEvent(eventId);

        log.info("началась обработка события");

        eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.IN_PROCESS);

        try {
            EventEntity event = objectMapper.readValue(json, EventEntity.class);
            switch (subtype) {
                case "ADD" -> {
                    CarInStockAddEvent addEvent = objectMapper.readValue(event.getPayload(), CarInStockAddEvent.class);
                    add(addEvent, eventIdAsString);
                }
                case "DELETE" -> {
                    CarInStockDeleteEvent deleteEvent = objectMapper.readValue(event.getPayload(), CarInStockDeleteEvent.class);
                    delete(deleteEvent, eventIdAsString);
                }
                default -> throw new MyMessageException("Такого подтипа событий для машин в наличии не предусмотрено");
            }
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.SUCCESS);

        } catch (JsonProcessingException jsonException) {
            log.error("событие, полученное в очереди машин в наличии не получилось сериализовать");
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw new MyMessageException("событие c id " + eventIdAsString + ", переданное в очередь машин в наличии не получилось сериализовать: " + jsonException.getMessage());
        } catch (Exception exception) {
            eventConsumerService.changeEventStatus(eventId, ConsumeEventStatus.FAILED);
            throw exception;
        } finally {
            MDC.clear();
        }
    }



    private void add(CarInStockAddEvent carInStockAddEvent, String eventId) {

        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события добавления машины в наличии");
            ConfigurationInOrderEntity baseConfigurationEntity = carConfigurationRepository.findById(carInStockAddEvent.getBaseConfigurationId())
                    .orElseThrow(() -> new EntityNotFoundException("нет конфигурации с таким айди"));
            ConfigurationInOrder baseConfiguration = configurationMapper.toDomain(baseConfigurationEntity);
            CarInOrder car = CarInOrder.builder()
                    .id(carInStockAddEvent.getId())
                    .price(new Price(carInStockAddEvent.getPrice()))
                    .brand(carInStockAddEvent.getBrand())
                    .model(carInStockAddEvent.getModel())
                    .bodywork(carInStockAddEvent.getBodywork())
                    .fuelType(carInStockAddEvent.getFuelType())
                    .enginePower(new EnginePower(carInStockAddEvent.getEnginePower()))
                    .engineCapacity(new EngineCapacity(carInStockAddEvent.getEngineCapacity()))
                    .gearShiftBox(carInStockAddEvent.getGearShiftBox())
                    .vehicleDrive(carInStockAddEvent.getVehicleDrive())
                    .color(carInStockAddEvent.getColor())
                    .otherBaseConfiguration(baseConfiguration)
                    .otherConfiguration(baseConfiguration)
                    .build();

            CarInStockInOrderEntity carInStockEntity = carInOrderMapper.toCarInStock(car);
            carInStockRepository.save(carInStockEntity);
            log.info("событие добавления добавления машины в наличии обработано успешно");
        } catch (Exception exception) {
            log.error("во время обработки события добавления добавления машины в наличии произошла ошибка");
            throw exception;
        } finally {
            MDC.clear();
        }
    }


    private void delete(CarInStockDeleteEvent carInstockDeleteEvent, String eventId){
        MDC.put("event.id", eventId);
        try {
            log.info("начинается обработка события удаление машины в наличии");
            carInStockRepository.deleteById(carInstockDeleteEvent.getId());
            log.info("событие удаления машины в наличии обработано успешно");
        }catch (Exception exception) {
            log.error("во время обработки события удаления машины в наличии произошла ошибка");
            throw exception;
        }finally {
            MDC.clear();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public CarResponseInOrderDTO viewCar(UUID carId) {

        log.info("обработа запроса на поиск машины на сервие заказов по grpc с id {} началась", carId);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) auth.getPrincipal();
        String jwtString = jwt.getTokenValue();

        GetCarWithIdRequest request = GetCarWithIdRequest
                .newBuilder()
                .setId(carId.toString())
                .build();

        Metadata headers = new Metadata();
        Metadata.Key<String> authorization = Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);
        headers.put(authorization, "Bearer " + jwtString);

        ClientInterceptor interceptor = MetadataUtils.newAttachHeadersInterceptor(headers);

        stub = CarInStockFromWarehouseServiceGrpc.newBlockingStub(channel).withInterceptors(interceptor);

        CarResponse response;

        try {
            response = stub.withDeadlineAfter(5, TimeUnit.SECONDS).getCarById(request);
            log.info("запрос на поиск машины из сервиса заказов по grpc с id {} отправлен", carId);
        } catch (StatusRuntimeException exception) {
            log.error("запрос на поиск машины из сервиса заказов по grpc с id {} вернул ошибку" + exception.getMessage(), carId);
            Status.Code code = exception.getStatus().getCode();
            switch (code){
                case Status.Code.UNAVAILABLE : throw new MyGrpcException("grpc storageService не доступен", Status.Code.UNAVAILABLE);
                case Status.Code.DEADLINE_EXCEEDED : throw new MyGrpcException("отклик grpc storageService ожидается дольше 5ти секунд", Status.Code.DEADLINE_EXCEEDED);
                case Status.Code.DATA_LOSS : throw new EntityNotFoundException("машины с требуемым id не найдено");
                default : throw new MyGrpcException(exception.getMessage(), code);
            }
        }
        catch (Exception exception){
            log.error("запрос на поиск машины из сервиса заказов по grpc с id {} вернул ошибку" + exception.getMessage(), carId);
            throw exception;
        }

        log.info("запрос на поиск машины из сервиса заказов по grpc с id {} обработан успешно", carId);
        return carInOrderMapper.toResponse(response);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public Page<CarResponseInOrderDTO> viewCars(Pageable pageable) {

        log.info("обработа запроса на предоставление машин в сервисе заказов по grpc началась");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) auth.getPrincipal();
        String jwtString = jwt.getTokenValue();

        GetCarsWithPageableRequest request = GetCarsWithPageableRequest
                .newBuilder()
                .setPageNumber(pageable.getPageNumber())
                .setPageSize(pageable.getPageSize())
                .build();

        Metadata metadata = new Metadata();
        Metadata.Key<String> authorization = Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);
        metadata.put(authorization, "Bearer " + jwtString);

        ClientInterceptor interceptor = MetadataUtils.newAttachHeadersInterceptor(metadata);

        stub = CarInStockFromWarehouseServiceGrpc.newBlockingStub(channel).withInterceptors(interceptor);

        CarsResponse grpcResponse;

        try {
            grpcResponse = stub.withDeadlineAfter(5, TimeUnit.SECONDS).getCarsByPageable(request);
        } catch (StatusRuntimeException exception) {
            log.error("запрос на предоставление машин в сервисе заказов по grpc вернул ошибку" + exception.getMessage());
            Status.Code code = exception.getStatus().getCode();
            switch (code){
                case Status.Code.UNAVAILABLE : throw new MyGrpcException("grpc storageService не доступен", Status.Code.UNAVAILABLE);
                case Status.Code.DEADLINE_EXCEEDED : throw new MyGrpcException("отклик grpc storageService ожидается дольше 5ти секунд", Status.Code.DEADLINE_EXCEEDED);
                default : throw new MyGrpcException(exception.getMessage(), code);
            }
        }
        catch (Exception exception){
            log.error("запрос на предоставление машин в сервисе заказов по grpc вернул ошибку" + exception.getMessage());
            throw exception;
        }

        List<CarResponse> carResponses = grpcResponse.getCarsList();
        Page<CarResponse> pageResponse = new PageImpl<>(carResponses);

        log.info("запрос на предоставление машин в сервисе заказов по grpc обработан успешно");

        return pageResponse.map(carInOrderMapper::toResponse);

    }


}
