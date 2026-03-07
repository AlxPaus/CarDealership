package ru.paus.application.contracts;

import ru.paus.domain.car.Detail;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DetailRepository {
    void add(Detail detail);
    Optional<Detail> findDetail(UUID id);
    List<Detail> getDetails();
    void deleteDetail(UUID id);
}
