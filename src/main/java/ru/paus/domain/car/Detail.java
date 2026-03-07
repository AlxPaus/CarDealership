package ru.paus.domain.car;

import ru.paus.domain.exceptions.IncompatibleComponentException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Detail {
    private final UUID id;
    private final DetailCategory detailCategory;
    private String name;
    private final Map<String, Long> compatibleModelsPrice = new HashMap<String, Long>();

    public Detail(DetailCategory detailCategory, String name) {
        this.id = UUID.randomUUID();
        this.detailCategory = detailCategory;
        this.name = name;
    }

    public void addCompatible(String carName, Long surcharge) {
        compatibleModelsPrice.put(carName, surcharge);
    }

    public void changeCompatibleSurcharge(String carName, Long surcharge) {
        compatibleModelsPrice.put(carName, surcharge);
    }

    public void removeCompatible(String carName) {
        compatibleModelsPrice.remove(carName);
    }

    public Long getSurcharge(String carName) {
        if (!compatibleModelsPrice.containsKey(carName)) {
            throw new IncompatibleComponentException
                    ("Detail " + name + " is incompatible with model " + carName);
        }
        return compatibleModelsPrice.get(carName);
    }

    public boolean isCompatibleWith(String carName) {
        return compatibleModelsPrice.containsKey(carName);
    }

    public UUID getId() {
        return id;
    }

    public DetailCategory getDetailCategory() {
        return detailCategory;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
