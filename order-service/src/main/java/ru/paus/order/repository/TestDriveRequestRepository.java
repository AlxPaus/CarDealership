package ru.paus.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.paus.order.domain.TestDriveRequest;

import java.util.List;
import java.util.UUID;

@Repository
public interface TestDriveRequestRepository extends JpaRepository<TestDriveRequest, UUID> {
    List<TestDriveRequest> findAllByClientId(UUID clientId);

}