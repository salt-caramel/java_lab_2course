package ru.tkachenko.mapper.detail;

import org.modelmapper.AbstractConverter;
import ru.tkachenko.businesslogic.domain.detail.entities.*;
import ru.tkachenko.mapper.MyMappingException;


public class ConverterFromDetailClassToString extends AbstractConverter<DetailInOrder, String>{

    @Override
    protected String convert(DetailInOrder source) {
        if(source instanceof InteriorInOrder){
            return "Interior";
        }else if(source instanceof RudderInOrder){
            return "Rudder";
        }else if(source instanceof WheelsInOrder){
            return "Wheels";
        }else if(source instanceof TransmissionInOrder){
            return "Transmission";
        }
        throw new MyMappingException("невозможный вид детали");
    }
}
