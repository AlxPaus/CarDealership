package ru.paus.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.paus.domain.order.stock.InStockOrder;

import java.util.List;
import java.util.UUID;

@Repository
public interface InStockOrderRepository extends JpaRepository<InStockOrder, UUID> {
    List<InStockOrder> findAllByClientId(UUID clientId);
}