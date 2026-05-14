package ru.paus.storage.presentation.dto;

import java.util.UUID;

public class CarDTO {
    public record Response(
            UUID id,
            String brand,
            String model,
            Long basePrice,
            boolean availableForTestDrive,
            String bodyType,
            String fuelType,
            String enginePower,
            String engineVolume,
            String transmission,
            String driveType,
            String color
    ) {}
}