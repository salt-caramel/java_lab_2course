package ru.tkachenko.businesslogic.domain.clients.entities;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;


@Getter
@Builder
public class Client {
    private UUID id;
    private String name;
}
