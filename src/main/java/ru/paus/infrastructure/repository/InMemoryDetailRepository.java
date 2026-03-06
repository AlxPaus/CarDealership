package ru.paus.infrastructure.repository;

import ru.paus.application.contracts.DetailRepository;
import ru.paus.domain.car.Detail;

import java.util.*;

public class InMemoryDetailRepository implements DetailRepository {
    private final Map<UUID, Detail> storage = new HashMap<>();

    @Override
    public void add(Detail detail) {
        if (detail.getId() == null) {
            detail.setId(UUID.randomUUID());
        }
        storage.put(detail.getId(),detail);
    }

    @Override
    public Optional<Detail> findDetail(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Detail> getDetails() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteDetail(UUID id) {
        storage.remove(id);
    }
}
