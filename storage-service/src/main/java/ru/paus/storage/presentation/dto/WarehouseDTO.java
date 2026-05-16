package ru.paus.storage.presentation.dto;

import ru.paus.storage.domain.DetailCategory;

import java.util.UUID;

public class WarehouseDTO {
    public record CreateCarRequest(String brand, String model, Long price) {}
    public record CreateDetailRequest(DetailCategory category, String name) {}
    public record UpdatePriceRequest(Long newPrice) {}
    public record UpdateNameRequest(String newName) {}
    public record DetailResponse(UUID id, String category, String name) {}
}