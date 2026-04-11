package ru.tkachenko.dto.client;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ClientRequestDTO {
    private UUID id;
    private String name;
}
