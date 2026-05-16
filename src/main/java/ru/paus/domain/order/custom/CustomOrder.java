package ru.paus.domain.order.custom;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.domain.BaseEntity;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.exceptions.IncompatibleComponentException;
import ru.paus.domain.user.User;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "custom_orders")
@SQLRestriction("removed = false")
public class CustomOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @ManyToMany
    @JoinTable(
            name = "custom_order_new_details",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "detail_id")
    )
    @MapKey(name = "detailCategory")
    private final Map<DetailCategory, Detail> newDetails = new HashMap<>();

    @Column(name = "state", nullable = false)
    @Convert(converter = CustomOrderStateConverter.class)
    private CustomOrderState state;

    protected CustomOrder() {
    }

    public CustomOrder(Car baseCar, User manager, User client) {
        this.car = baseCar;
        this.manager = manager;
        this.client = client;
        this.state = new CreatedCustomState();
    }

    public void changeDetail(Detail detail) {
        state.changeDetail(this);
        if (!detail.isCompatibleWith(this.car.getCarName())) {
            throw new IncompatibleComponentException("Деталь " + detail.getName() +
                    " несовместима с " + this.car.getCarName());
        }
        newDetails.put(detail.getDetailCategory(), detail);
    }

    public Long getPrice() {
        return car.getBasePrice() + newDetails.values().stream().
                mapToLong(part -> part.getSurcharge(car.getCarName())).sum();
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

    public User getClient() {
        return client;
    }

    public User getManager() {
        return manager;
    }

    public Car getCar() {
        return car;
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