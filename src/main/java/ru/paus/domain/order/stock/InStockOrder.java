package ru.paus.domain.order.stock;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.domain.BaseEntity;
import ru.paus.domain.car.Car;
import ru.paus.domain.user.User;


@Entity
@Table(name = "in_stock_orders")
@SQLRestriction("removed = false")
public class InStockOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(name = "state", nullable = false)
    @Convert(converter = InStockOrderStateConverter.class)
    private InStockOrderState state;

    protected InStockOrder() {

    }

    public InStockOrder(User client, User manager, Car car) {
        this.client = client;
        this.manager = manager;
        this.car = car;
        this.state = new CreatedInStockState();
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

    public void readyForPickup() {
        state.readyForPickup(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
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
