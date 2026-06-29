package ru.tkachenko.mapper.detail;

import org.modelmapper.AbstractConverter;
import ru.tkachenko.businesslogic.domain.detail.entities.*;
import ru.tkachenko.mapper.MyMappingException;


public class ConverterFromDetailClassToString extends AbstractConverter<DetailInWarehouse, String>{

    @Override
    protected String convert(DetailInWarehouse source) {
        if(source instanceof InteriorInWarehouse){
            return "Interior";
        }else if(source instanceof RudderInWarehouse){
            return "Rudder";
        }else if(source instanceof WheelsInWarehouse){
            return "Wheels";
        }else if(source instanceof TransmissionInWarehouse){
            return "Transmission";
        }
        throw new MyMappingException("невозможный вид детали");
    }
}
