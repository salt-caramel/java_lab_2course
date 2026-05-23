package ru.tkachenko.businesslogic.messaging.events;

public enum EventType {
    DETAIL("detail"),
    CONFIGURATION("configuration"),
    CAR_IN_STOCK("car_in_stock"),
    ORDER_IN_STOCK("order_in_ctock"),
    ORDER_WITH_SPECIFIC_CONFIGURATION("order_with_specific_configuration");

    private String stringName;

    EventType(String stringName){
        this.stringName = stringName;
    }

    @Override
    public String toString(){
        return stringName;
    }
}
