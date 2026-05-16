package ru.paus.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.paus.domain.car.Detail;

import java.util.UUID;

@Repository
public interface DetailRepository extends JpaRepository<Detail, UUID> {
}