package ru.tkachenko.businesslogic.messaging.events;

public enum EventSubtype {

    ADD("ADD"),
    EDIT("EDIT"),
    DELETE("DELETE"),
    APPROVE("APPROVE"),
    REJECT("REJECT"),
    REQUEST("REQUEST");

    private String stringName;

    EventSubtype(String stringName){
        this.stringName = stringName;
    }

    @Override
    public String toString(){
        return stringName;
    }

}
