package ru.tkachenko.dto.client;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ClientResponseDTO {
    private UUID id;
    private String name;
}
