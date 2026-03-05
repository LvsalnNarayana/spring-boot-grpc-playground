package com.playground.spring_boot_grpc_parent.grpc;

import com.example.serviceb.proto.*;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RecordServiceClient {

    @GrpcClient("record-service")
    private RecordServiceGrpc.RecordServiceBlockingStub recordStub;

    public RecordResponse createRecord(CreateRecordRequest recordRequest) {

        CreateRecordRequest request = CreateRecordRequest.newBuilder()
                .setTitle(recordRequest.getTitle())
                .setDescription(recordRequest.getDescription())
                .setUserId(recordRequest.getUserId())
                .build();

        return recordStub.createRecord(request);
    }

    public RecordResponse getRecord(String recordId) {

        GetRecordRequest request = GetRecordRequest.newBuilder()
                .setId(recordId)
                .build();

        return recordStub.getRecord(request);
    }

    public RecordResponse updateRecord(UpdateRecordRequest recordPatchRequest) {

        return recordStub.updateRecord(recordPatchRequest);
    }

    public DeleteRecordResponse deleteRecord(String recordId) {

        DeleteRecordRequest request = DeleteRecordRequest.newBuilder()
                .setId(recordId)
                .build();

        return recordStub.deleteRecord(request);
    }

    public RecordListResponse getUserRecords(String userId) {

        GetUserRecordsRequest request = GetUserRecordsRequest.newBuilder()
                .setUserId(userId)
                .build();

        return recordStub.getUserRecords(request);
    }

    public RecordResponse likeRecord(String recordId, String userId) {

        LikeRecordRequest request = LikeRecordRequest.newBuilder()
                .setRecordId(recordId)
                .setUserId(userId)
                .build();

        return recordStub.likeRecord(request);
    }

    public RecordResponse unlikeRecord(String recordId, String userId) {

        UnlikeRecordRequest request = UnlikeRecordRequest.newBuilder()
                .setRecordId(recordId)
                .setUserId(userId)
                .build();

        return recordStub.unlikeRecord(request);
    }
}