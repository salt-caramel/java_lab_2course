package ru.tkachenko.businesslogic.domain.clients;

import lombok.Getter;

import java.util.UUID;

public class Client{
    @Getter
    final UUID clientId = UUID.randomUUID() ;
}
