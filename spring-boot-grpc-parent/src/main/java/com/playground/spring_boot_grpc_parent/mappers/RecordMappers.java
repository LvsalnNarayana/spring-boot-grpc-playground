package com.playground.spring_boot_grpc_parent.mappers;

import com.example.serviceb.proto.CreateRecordRequest;
import com.example.serviceb.proto.Record;
import com.example.serviceb.proto.RecordResponse;
import com.example.serviceb.proto.UpdateRecordRequest;
import com.playground.spring_boot_grpc_parent.model.RecordRequestModel;
import com.playground.spring_boot_grpc_parent.model.RecordResponseModel;

import java.util.UUID;

public class RecordMappers {

    private RecordMappers() {}

    // REST → Proto (Create)
    public static CreateRecordRequest requestToCreateProto(
            RecordRequestModel request,
            String userId) {

        return CreateRecordRequest.newBuilder()
                .setTitle(request.getTitle())
                .setDescription(request.getDescription())
                .setUserId(userId)
                .build();
    }

    // REST → Proto (Update)
    public static UpdateRecordRequest requestToUpdateProto(
            RecordRequestModel request,
            String recordId) {

        return UpdateRecordRequest.newBuilder()
                .setId(recordId)
                .setTitle(request.getTitle())
                .setDescription(request.getDescription())
                .build();
    }

    // Proto → REST
    public static RecordResponseModel protoToResponse(RecordResponse response) {

        Record protoRecord = response.getRecord();

        RecordResponseModel model = new RecordResponseModel();

        model.setId(UUID.fromString(protoRecord.getId()));
        model.setTitle(protoRecord.getTitle());
        model.setDescription(protoRecord.getDescription());
        model.setUserId(UUID.fromString(protoRecord.getUserId()));
        model.setStatus(protoRecord.getStatus());
        model.setLikes(protoRecord.getLikes());
        model.setCreatedAt(protoRecord.getCreatedAt());
        model.setUpdatedAt(protoRecord.getUpdatedAt());

        return model;
    }
}