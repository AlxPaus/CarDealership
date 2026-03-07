package ru.paus.domain.order.custom;

import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.exceptions.DomainValidationException;
import ru.paus.domain.exceptions.IncompatibleComponentException;
import ru.paus.domain.user.User;

import java.util.*;

public class CustomOrder {
    private UUID id;
    private final User client;
    private final User manager;
    private final Car baseCar;
    private final Map<DetailCategory, Detail> newDetails = new HashMap<>();
    private CustomOrderState state;

    public CustomOrder(Car baseCar, User manager, User client, UUID id) {
        this.baseCar = baseCar;
        this.manager = manager;
        this.client = client;
        this.id = id;
        this.state = new CreatedCustomState();
    }

    public void changeDetail(Detail detail) {
        state.changeDetail(this);
        if (!detail.isCompatibleWith(this.baseCar.getCarName())) {
            throw new IncompatibleComponentException("Деталь " + detail.getName() +
                    " несовместима с " + this.baseCar.getCarName());
        }
        newDetails.put(detail.getDetailCategory(), detail);
    }

    public Long getPrice() {
        return baseCar.getBasePrice() + newDetails.values().stream().
                mapToLong(part -> part.getSurcharge(baseCar.getCarName())).sum();
    }

    public void validateConfiguration() {
        Map<DetailCategory, Detail> detailConfiguration = new HashMap<>(baseCar.getBaseDetails());
        detailConfiguration.putAll(newDetails);

        for (DetailCategory category : DetailCategory.values()) {
            if (category.isRequired() && !detailConfiguration.containsKey(category)) {
                throw new DomainValidationException("Отсутствует обязательный узел: " + category.getName());
            }
        }
    }

    public void approve() {
        state.approve(this);
    }

    public void waitForPayment() {
        state.waitPayment(this);
    }

    public void pay() {
        state.pay(this);
    }

    public void waitForDelivery() {
        state.waitDelivery(this);
    }

    public void readyForPickup() {
        state.readyForPickup(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getClient() {
        return client;
    }

    public User getManager() {
        return manager;
    }

    public Car getBaseCar() {
        return baseCar;
    }

    public Map<DetailCategory, Detail> getNewDetails() {
        return Collections.unmodifiableMap(newDetails);
    }

    public CustomOrderState getState() {
        return state;
    }

    public void setState(CustomOrderState state) {
        this.state = state;
    }


}
