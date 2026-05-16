package ru.paus.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.paus.storage.order.AssemblyOrder;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssemblyOrderRepository extends JpaRepository<AssemblyOrder, UUID> {

    Optional<AssemblyOrder> findBySourceOrderId(UUID sourceOrderId);
}