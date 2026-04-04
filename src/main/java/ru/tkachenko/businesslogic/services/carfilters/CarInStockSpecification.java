package ru.tkachenko.businesslogic.services.carfilters;

import org.springframework.data.jpa.domain.Specification;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;

import java.math.BigDecimal;

public class CarInStockSpecification {

    public static Specification<CarInStockEntity> hasPriceFrom(BigDecimal fromPrice){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.ge(root.get("price").get("price"), fromPrice);
    }

    public static Specification<CarInStockEntity> hasPriceTo(BigDecimal toPrice){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.ge(root.get("price").get("price"), toPrice);
    }

    public static Specification<CarInStockEntity> hasBrand(String brand){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("brand"), brand);
    }

    public static Specification<CarInStockEntity> hasModel(String model){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("model"), model);
    }

    public static Specification<CarInStockEntity> hasBodywork(String bodywork){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("bodywork"), bodywork);
    }

    public static Specification<CarInStockEntity> hasFuelType(String fuelType){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("fuelType"), fuelType);
    }

    public static Specification<CarInStockEntity> hasEnginePower(double enginePower){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("enginePower"), enginePower);
    }

    public static Specification<CarInStockEntity> hasEngineCapacity(double engineCapacity){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("engineCapacity"), engineCapacity);
    }

    public static Specification<CarInStockEntity> hasGearShiftBox(String gearShiftBox){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("gearShiftBox"), gearShiftBox);
    }

    public static Specification<CarInStockEntity> hasVehicleDrive(String vehicleDrive){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("vehicleDrive"), vehicleDrive);
    }

    public static Specification<CarInStockEntity> hasColor(String color){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("color"), color);
    }

    public static Specification<CarInStockEntity> hasDetailVariant(String variant){
        return (root, query, criteriaBuilder) ->{
            query.distinct(true);
            return criteriaBuilder.equal(root.join("baseConfiguration").joinMap("details").value().get("variant"), variant);
        };
    }

}
