package com.playground.spring_boot_grpc_service_b.grpcService;

import com.example.serviceb.proto.*;
import com.playground.spring_boot_grpc_service_b.entity.RecordEntity;
import com.playground.spring_boot_grpc_service_b.mappers.RecordMappers;
import com.playground.spring_boot_grpc_service_b.models.RecordRequestModel;
import com.playground.spring_boot_grpc_service_b.service.interfaces.RecordServiceInterface;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.UUID;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class RecordGrpcService extends RecordServiceGrpc.RecordServiceImplBase {

    private final RecordServiceInterface recordService;

    // ─────────────────────────────
    // CREATE
    // ─────────────────────────────
    @Override
    public void createRecord(CreateRecordRequest request,
                             StreamObserver<RecordResponse> responseObserver) {

        try {
            RecordRequestModel model =
                    RecordMappers.protoToRequest(request);

            RecordEntity entity =
                    recordService.createRecord(model);

            RecordResponse response = RecordResponse.newBuilder()
                    .setRecord(RecordMappers.entityToProto(entity))
                    .setMessage("Record created successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception ex) {
            log.error("CreateRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to create record")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // GET
    // ─────────────────────────────
    @Override
    public void getRecord(GetRecordRequest request,
                          StreamObserver<RecordResponse> responseObserver) {

        try {
            UUID id = UUID.fromString(request.getId());

            RecordEntity entity =
                    recordService.getRecordById(id);

            RecordResponse response = RecordResponse.newBuilder()
                    .setRecord(RecordMappers.entityToProto(entity))
                    .setMessage("Record fetched successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Invalid UUID format")
                            .asRuntimeException()
            );
        } catch (EntityNotFoundException ex) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("GetRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // UPDATE
    // ─────────────────────────────
    @Override
    public void updateRecord(UpdateRecordRequest request,
                             StreamObserver<RecordResponse> responseObserver) {

        try {
            UUID id = UUID.fromString(request.getId());

            RecordRequestModel model =
                    RecordMappers.protoToRequest(request);

            RecordEntity updated =
                    recordService.updateRecordById(id, model);

            RecordResponse response = RecordResponse.newBuilder()
                    .setRecord(RecordMappers.entityToProto(updated))
                    .setMessage("Record updated successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Invalid UUID format")
                            .asRuntimeException()
            );
        } catch (EntityNotFoundException ex) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("UpdateRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // DELETE
    // ─────────────────────────────
    @Override
    public void deleteRecord(DeleteRecordRequest request,
                             StreamObserver<DeleteRecordResponse> responseObserver) {

        try {
            UUID id = UUID.fromString(request.getId());

            String serviceResponse = recordService.deleteRecordById(id);

            DeleteRecordResponse response = DeleteRecordResponse.newBuilder()
                    .setMessage(serviceResponse)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Invalid UUID format")
                            .asRuntimeException()
            );
        } catch (EntityNotFoundException ex) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("DeleteRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // GET USER RECORDS
    // ─────────────────────────────
    @Override
    public void getUserRecords(GetUserRecordsRequest request,
                               StreamObserver<RecordListResponse> responseObserver) {

        try {
            UUID userId = UUID.fromString(request.getUserId());

            List<RecordEntity> records =
                    recordService.getUserRecords(userId);
            log.info(records.toString());
            RecordListResponse response = RecordListResponse.newBuilder()
                    .addAllRecords(RecordMappers.entityListToProto(records))
                    .setMessage("User records fetched successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Invalid UUID format")
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("GetUserRecords error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // LIKE
    // ─────────────────────────────
    @Override
    public void likeRecord(LikeRecordRequest request,
                           StreamObserver<RecordResponse> responseObserver) {

        try {
            UUID recordId = UUID.fromString(request.getRecordId());
            UUID userId = UUID.fromString(request.getUserId());

            RecordEntity updated =
                    recordService.likeRecord(recordId, userId);

            RecordResponse response = RecordResponse.newBuilder()
                    .setRecord(RecordMappers.entityToProto(updated))
                    .setMessage("Record liked")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception ex) {
            log.error("LikeRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to like record")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // UNLIKE
    // ─────────────────────────────
    @Override
    public void unlikeRecord(UnlikeRecordRequest request,
                             StreamObserver<RecordResponse> responseObserver) {

        try {
            UUID recordId = UUID.fromString(request.getRecordId());
            UUID userId = UUID.fromString(request.getUserId());

            RecordEntity updated =
                    recordService.unlikeRecord(recordId, userId);

            RecordResponse response = RecordResponse.newBuilder()
                    .setRecord(RecordMappers.entityToProto(updated))
                    .setMessage("Record unliked")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception ex) {
            log.error("UnlikeRecord error", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to unlike record")
                            .asRuntimeException()
            );
        }
    }
}