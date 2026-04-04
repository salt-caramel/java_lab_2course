package ru.tkachenko.businesslogic.domain.clients.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Getter
@NoArgsConstructor
public class Client {
    private UUID id;
    private String name;

    public Client(String name){
        this.name = name;
    }
}
