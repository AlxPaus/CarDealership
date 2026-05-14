package ru.paus.order.domain.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ru.paus.common.domain.BaseEntity;
import ru.paus.common.domain.user.User;

import java.util.UUID;

@Getter
@Entity
@Table(name = "in_stock_orders")
public class InStockOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @Setter
    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Setter
    @Column(name = "state", nullable = false)
    @Convert(converter = InStockOrderStateConverter.class)
    private InStockOrderState state = new CreatedInStockState();

    protected InStockOrder() {}

    public InStockOrder(User client, User manager, UUID carId) {
        this.client = client;
        this.manager = manager;
        this.carId = carId;
    }

    public void approve() { state.approve(this); }
    public void cancel() { state.cancel(this); }
    public void pay() { state.pay(this); }
    public void waitForPayment() { state.waitPayment(this); }
    public void readyForPickup() { state.readyForPickup(this); }
    public void complete() { state.complete(this); }

}