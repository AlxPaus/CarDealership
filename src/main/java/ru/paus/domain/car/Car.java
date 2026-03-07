package ru.paus.domain.car;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Car {
    private final UUID id;
    private final String brand;
    private final String model;
    private Long basePrice;
    private final Map<DetailCategory, Detail> baseDetails = new HashMap<>();
    boolean availableForTestDrive = false;

    public Car(String brand, String model, Long basePrice) {
        this.id = UUID.randomUUID();
        this.brand = brand;
        this.model = model;
        this.basePrice = basePrice;
    }

    public void addDetail(Detail detail) {
        baseDetails.put(detail.getDetailCategory(), detail);
    }

    public Detail getDetailByCategory(DetailCategory category) {
        return baseDetails.get(category);
    }


    public String getCarName() {
        return brand + " " + model;
    }

    public UUID getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public Long getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Long basePrice) {
        this.basePrice = basePrice;
    }

    public Map<DetailCategory, Detail> getBaseDetails() {
        return Collections.unmodifiableMap(baseDetails);
    }

    public boolean isAvailableForTestDrive() {
        return availableForTestDrive;
    }

    public void setAvailableForTestDrive(boolean availableForTestDrive) {
        this.availableForTestDrive = availableForTestDrive;
    }


}
