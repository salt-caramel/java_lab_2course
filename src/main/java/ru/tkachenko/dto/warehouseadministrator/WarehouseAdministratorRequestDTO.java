package ru.tkachenko.dto.warehouseadministrator;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Getter
public class WarehouseAdministratorRequestDTO {
    private UUID id;
    private String name;
}
