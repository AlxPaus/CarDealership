package ru.paus.domain.order.stock;

import ru.paus.domain.car.Car;
import ru.paus.domain.user.User;

import java.util.Optional;
import java.util.UUID;

public class InStockOrder {
    private final UUID id;
    private final User client;
    private final User manager;
    private Car car;
    private InStockOrderState state;

    public InStockOrder(UUID id, User client, User manager, Car car) {
        this.id = id;
        this.client = client;
        this.manager = manager;
        this.car = car;
        this.state = new CreatedInStockState();
    }

    public void approve() {
        state.approve(this);
    }

    public void waitPayment() {
        state.waitPayment(this);
    }

    public void pay() {
        state.pay(this);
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

    public User getClient() {
        return client;
    }

    public User getManager() {
        return manager;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public InStockOrderState getState() {
        return state;
    }

    public void setState(InStockOrderState state) {
        this.state = state;
    }
}
