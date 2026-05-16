package ru.paus.order.domain;

import jakarta.persistence.*;
import lombok.Getter;
import ru.paus.common.domain.BaseEntity;
import ru.paus.common.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "test_drive_requests")
public class TestDriveRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    protected TestDriveRequest() {}

    public TestDriveRequest(User client, UUID carId, LocalDateTime startDateTime) {
        this.client = client;
        this.carId = carId;
        this.startDateTime = startDateTime;
    }

}