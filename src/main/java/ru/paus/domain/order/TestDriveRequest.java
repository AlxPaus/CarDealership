package ru.paus.domain.order;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.domain.BaseEntity;
import ru.paus.domain.car.Car;
import ru.paus.domain.user.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_drive_requests")
@SQLRestriction("removed = false")
public class TestDriveRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime time;

    protected TestDriveRequest() {}

    public TestDriveRequest(User user, Car car, LocalDateTime startDateTime) {
        this.client = user;
        this.car = car;
        this.time = startDateTime;
    }

    public User getClient() {
        return client;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public LocalDateTime getTime() {
        return time;
    }
}