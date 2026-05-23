package ru.tkachenko.dto.detail;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.*;

@Getter
@Builder
public class DetailInWarehouseRequestDTO {
    private UUID id;
    private String variant;
    private BigDecimal price;
    private String discriminatorValue;
    private HashMap<String, HashSet<String>> supportedModels;
    private Integer remains;
}
