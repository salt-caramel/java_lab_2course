package ru.tkachenko.businesslogic.services.carfilters.models;

public class InvalidFilterArgumentException extends Exception  {
    public InvalidFilterArgumentException(){
        super("неверные настройки фильтрации");
    }

    public InvalidFilterArgumentException(String message){
        super(message);
    }
}
