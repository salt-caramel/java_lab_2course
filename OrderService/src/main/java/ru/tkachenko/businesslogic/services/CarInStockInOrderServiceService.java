package ru.tkachenko.businesslogic.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tkachenko.businesslogic.domain.EngineCapacity;
import ru.tkachenko.businesslogic.domain.EnginePower;
import ru.tkachenko.businesslogic.domain.Price;
import ru.tkachenko.businesslogic.domain.car.entitites.CarInOrder;
import ru.tkachenko.businesslogic.domain.configuration.entities.ConfigurationInOrder;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.businesslogic.messaging.config.RabbitConfig;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockAddEvent;
import ru.tkachenko.businesslogic.messaging.events.carsinstock.CarInStockDeleteEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationAddEvent;
import ru.tkachenko.businesslogic.messaging.events.configurations.ConfigurationEditEvent;
import ru.tkachenko.businesslogic.messaging.events.details.DetailDeleteEvent;
import ru.tkachenko.businesslogic.messaging.services.EventConsumerService;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;
import ru.tkachenko.dataaccess.entities.configuration.ConfigurationInOrderEntity;
import ru.tkachenko.dataaccess.entities.event.ConsumeEventStatus;
import ru.tkachenko.dataaccess.entities.event.EventEntity;
import ru.tkachenko.dataaccess.repositories.carinstockrepositories.CarInStockInOrderJpaRepository;
import ru.tkachenko.dataaccess.repositories.configuration.ConfigurationInOrderJpaRepository;
import ru.tkachenko.mapper.car.CarInOrderMapper;
import ru.tkachenko.mapper.configuration.ConfigurationInOrderMapper;

import java.util.UUID;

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

    @Autowired
    public CarInStockInOrderServiceService(CarInStockInOrderJpaRepository carInStockRepository,
                                           ConfigurationInOrderJpaRepository carConfigurationRepository,
                                           CarInOrderMapper carInOrderMapper,
                                           ConfigurationInOrderMapper configurationMapper,
                                           ObjectMapper objectMapper,
                                           EventConsumerService eventConsumerService){
        this.carInStockRepository = carInStockRepository;
        this.carConfigurationRepository = carConfigurationRepository;
        this.carInOrderMapper = carInOrderMapper;
        this.configurationMapper = configurationMapper;
        this.objectMapper = objectMapper;
        this.eventConsumerService = eventConsumerService;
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






}
