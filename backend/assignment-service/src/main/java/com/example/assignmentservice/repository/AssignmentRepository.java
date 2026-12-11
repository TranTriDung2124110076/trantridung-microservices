package com.example.assignmentservice.repository;

import com.example.assignmentservice.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    boolean existsByDeliveryId(Long deliveryId);

    Optional<Assignment> findByDeliveryId(Long deliveryId);

    long countByShipperNameAndStatus(String shipperName, String status);
}