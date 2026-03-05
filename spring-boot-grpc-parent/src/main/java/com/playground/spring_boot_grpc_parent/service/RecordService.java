package com.playground.spring_boot_grpc_parent.service;

import com.example.serviceb.proto.*;
import com.playground.spring_boot_grpc_parent.grpc.RecordServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final RecordServiceClient recordServiceClient;

    public RecordResponse createRecord(CreateRecordRequest request) {
        return recordServiceClient.createRecord(request);
    }

    public RecordResponse getRecord(String recordId) {
        return recordServiceClient.getRecord(recordId);
    }

    public RecordListResponse getUserRecords(String userId) {
        return recordServiceClient.getUserRecords(userId);
    }

    public RecordResponse updateRecord(UpdateRecordRequest request) {
        return recordServiceClient.updateRecord(request);
    }

    public RecordResponse likeRecord(String recordId, String userId) {
        return recordServiceClient.likeRecord(recordId, userId);
    }

    public RecordResponse unlikeRecord(String recordId, String userId) {
        return recordServiceClient.unlikeRecord(recordId, userId);
    }

    public DeleteRecordResponse deleteRecord(String recordId) {
        return recordServiceClient.deleteRecord(recordId);
    }
}