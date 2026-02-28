package ru.tkachenko.businesslogic.services;

import lombok.AllArgsConstructor;
import ru.tkachenko.businesslogic.domain.cars.models.Price;
import ru.tkachenko.businesslogic.domain.details.entities.Detail;
import ru.tkachenko.businesslogic.domain.details.services.*;
import ru.tkachenko.dataaccess.detailrepositories.DetailRepository;

import java.math.BigDecimal;
import java.util.*;

@AllArgsConstructor
public class DetailService {
    final DetailRepository detailRepository;

    public void AddCompetableModel(UUID detailId, String brand, String model){
        Detail detail = detailRepository.getById(detailId);
        if (!detail.getSupportedModels().containsKey(brand)){
            detail.getSupportedModels().put(brand, new HashSet<String>());
        }
        detail.getSupportedModels().get(brand).add(model);
    }

    public Detail addDetail(String detailType, String variant, String price, ArrayList<Map.Entry<String, String>> carModels){
        DetailBuilder detailBuilder;
        if(detailType == "Interior"){
            detailBuilder = new DetailBuilder(new InteriorFactory());
        }else if(detailType == "Rudder"){
            detailBuilder = new DetailBuilder(new RudderFactory());
        }else if(detailType == "Transmission"){
            detailBuilder = new DetailBuilder(new TransmissionFactory());
        }else if(detailType == "Wheels") {
            detailBuilder = new DetailBuilder(new WheelsFactory());
        }else{throw new IllegalArgumentException("такого типа узла нет");}

        Detail detail = detailBuilder.withVariant(variant)
                .withPrice(new Price(new BigDecimal(price)))
                .withModels(carModels)
                .build();
        detailRepository.add(detail);
        return detail;
    }

    public Collection<Detail> viewDetails(){
        return detailRepository.getAll();
    }

    public Detail viewDetail(UUID carId){
        return detailRepository.getById(carId);
    }
}
