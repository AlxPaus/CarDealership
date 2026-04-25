package ru.paus.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.paus.domain.order.custom.CustomOrder;

import java.util.List;
import java.util.UUID;

@Repository
public interface CustomOrderRepository extends JpaRepository<CustomOrder, UUID> {
    List<CustomOrder> findAllByClientId(UUID clientId);
}