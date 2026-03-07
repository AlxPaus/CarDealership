package ru.paus.domain.order;


import ru.paus.domain.car.Car;
import ru.paus.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

public class TestDriveRequest {
    private UUID id;
    private User user;
    private Car car;
    private LocalDateTime startDateTime;

    public TestDriveRequest(User user, Car car, LocalDateTime startTime) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.car = car;
        this.startDateTime = startTime;
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

}