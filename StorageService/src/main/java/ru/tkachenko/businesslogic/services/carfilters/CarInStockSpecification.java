package ru.tkachenko.businesslogic.services.carfilters;

import org.springframework.data.jpa.domain.Specification;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInWarehouseEntity;

import java.math.BigDecimal;

public class CarInStockSpecification {

    public static Specification<CarInStockInWarehouseEntity> hasPriceFrom(BigDecimal fromPrice){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.ge(root.get("price").get("price"), fromPrice);
    }

    public static Specification<CarInStockInWarehouseEntity> hasPriceTo(BigDecimal toPrice){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.ge(root.get("price").get("price"), toPrice);
    }

    public static Specification<CarInStockInWarehouseEntity> hasBrand(String brand){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("brand"), brand);
    }

    public static Specification<CarInStockInWarehouseEntity> hasModel(String model){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("model"), model);
    }

    public static Specification<CarInStockInWarehouseEntity> hasBodywork(String bodywork){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("bodywork"), bodywork);
    }

    public static Specification<CarInStockInWarehouseEntity> hasFuelType(String fuelType){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("fuelType"), fuelType);
    }

    public static Specification<CarInStockInWarehouseEntity> hasEnginePower(double enginePower){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("enginePower"), enginePower);
    }

    public static Specification<CarInStockInWarehouseEntity> hasEngineCapacity(double engineCapacity){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("engineCapacity"), engineCapacity);
    }

    public static Specification<CarInStockInWarehouseEntity> hasGearShiftBox(String gearShiftBox){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("gearShiftBox"), gearShiftBox);
    }

    public static Specification<CarInStockInWarehouseEntity> hasVehicleDrive(String vehicleDrive){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("vehicleDrive"), vehicleDrive);
    }

    public static Specification<CarInStockInWarehouseEntity> hasColor(String color){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("color"), color);
    }

    public static Specification<CarInStockInWarehouseEntity> hasDetailVariant(String variant){
        return (root, query, criteriaBuilder) ->{
            query.distinct(true);
            return criteriaBuilder.equal(root.join("baseConfiguration").joinMap("details").value().get("variant"), variant);
        };
    }

}
