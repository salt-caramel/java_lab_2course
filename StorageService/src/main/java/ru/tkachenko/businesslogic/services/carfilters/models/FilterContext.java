package ru.tkachenko.businesslogic.services.carfilters.models;

import java.math.BigDecimal;

public record FilterContext(BigDecimal priceFrom,
                            BigDecimal priceTo,
                            String brand,
                            String model,
                            String bodywork,
                            String fuelType,
                            double enginePower,
                            double engineCapacity,
                            String gearShiftBox,
                            String vehicleDriver,
                            String color,
                            String detailVariant) {}
