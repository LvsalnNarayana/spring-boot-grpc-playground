package com.playground.spring_boot_grpc_service_b.repository;

import com.playground.spring_boot_grpc_service_b.entity.RecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecordRepository extends JpaRepository<RecordEntity, UUID> {

    List<RecordEntity> findByUserId(UUID userId);

}