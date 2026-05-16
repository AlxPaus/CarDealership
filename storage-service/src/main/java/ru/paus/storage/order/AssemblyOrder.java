package ru.paus.storage.order;

import jakarta.persistence.*;
import ru.paus.common.domain.BaseEntity;

import java.util.UUID;

@Entity
@Table(name = "assembly_orders")
public class AssemblyOrder extends BaseEntity {

    @Column(name = "source_order_id", nullable = false)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssemblyOrderStatus status = AssemblyOrderStatus.CREATED;

    protected AssemblyOrder() {}

    public AssemblyOrder(UUID sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }

    public UUID getSourceOrderId() {
        return sourceOrderId;
    }

    public AssemblyOrderStatus getStatus() {
        return status;
    }

    public void setStatus(AssemblyOrderStatus status) {
        this.status = status;
    }
}