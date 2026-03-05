package com.playground.spring_boot_grpc_service_b.service.interfaces;

import com.playground.spring_boot_grpc_service_b.entity.RecordEntity;
import com.playground.spring_boot_grpc_service_b.models.RecordRequestModel;

import java.util.List;
import java.util.UUID;

public interface RecordServiceInterface {

    RecordEntity createRecord(RecordRequestModel request);

    RecordEntity getRecordById(UUID recordId);

    RecordEntity updateRecordById(UUID recordId, RecordRequestModel request);

    String deleteRecordById(UUID recordId);

    List<RecordEntity> getUserRecords(UUID userId);

    // Behavioral operations
    RecordEntity likeRecord(UUID recordId, UUID userId);

    RecordEntity unlikeRecord(UUID recordId, UUID userId);
}