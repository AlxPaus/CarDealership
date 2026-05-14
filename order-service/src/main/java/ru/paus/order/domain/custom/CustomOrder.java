package ru.paus.order.domain.custom;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ru.paus.common.domain.BaseEntity;
import ru.paus.common.domain.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "custom_orders")
public class CustomOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @ElementCollection
    @CollectionTable(name = "custom_order_details", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "detail_id")
    private List<UUID> detailIds = new ArrayList<>();

    @Setter
    @Column(name = "state", nullable = false)
    @Convert(converter = CustomOrderStateConverter.class)
    private CustomOrderState state = new CreatedCustomState();

    protected CustomOrder() {}

    public CustomOrder(UUID carId, User manager, User client) {
        this.carId = carId;
        this.manager = manager;
        this.client = client;
    }

    public void addDetail(UUID detailId) {
        this.detailIds.add(detailId);
    }

    public void approve() { state.approve(this); }
    public void cancel() { state.cancel(this); }
    public void pay() { state.pay(this); }
    public void waitForPayment() { state.waitPayment(this); }
    public void readyForPickup() { state.readyForPickup(this); }
    public void waitForDelivery() { state.waitDelivery(this); }
    public void complete() { state.complete(this); }

}