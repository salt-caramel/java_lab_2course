package ru.tkachenko.mapper.detail;

import org.modelmapper.AbstractConverter;
import ru.tkachenko.businesslogic.domain.details.entities.*;
import ru.tkachenko.mapper.MyMappingException;

public class ConverterFromDetailClassToString extends AbstractConverter<Detail, String>{

    @Override
    protected String convert(Detail source) {
        if(source instanceof Interior){
            return "Interior";
        }else if(source instanceof Rudder){
            return "Rudder";
        }else if(source instanceof Wheels){
            return "Wheels";
        }else if(source instanceof Transmission){
            return "Transmission";
        }
        throw new MyMappingException("невозможный вид детали");
    }
}
