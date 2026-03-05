package com.playground.spring_boot_grpc_service_b.mappers;

import com.example.serviceb.proto.CreateRecordRequest;
import com.example.serviceb.proto.UpdateRecordRequest;
import com.example.serviceb.proto.Record;
import com.playground.spring_boot_grpc_service_b.entity.RecordEntity;
import com.playground.spring_boot_grpc_service_b.models.RecordRequestModel;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class RecordMappers {

    private RecordMappers() {}

    // ─────────────────────────────────────────────
    // Proto → RequestModel (Create)
    // ─────────────────────────────────────────────
    public static RecordRequestModel protoToRequest(CreateRecordRequest proto) {

        RecordRequestModel model = new RecordRequestModel();
        model.setTitle(proto.getTitle());
        model.setDescription(proto.getDescription());
        model.setUserId(UUID.fromString(proto.getUserId()));

        return model;
    }

    // ─────────────────────────────────────────────
    // Proto → RequestModel (Update)
    // ─────────────────────────────────────────────
    public static RecordRequestModel protoToRequest(UpdateRecordRequest proto) {

        RecordRequestModel model = new RecordRequestModel();
        model.setTitle(proto.getTitle());
        model.setDescription(proto.getDescription());

        return model;
    }

    // ─────────────────────────────────────────────
    // RequestModel → Entity (Create)
    // ─────────────────────────────────────────────
    public static RecordEntity requestToEntity(
            RecordRequestModel request
    ) {

        return RecordEntity.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .userId(request.getUserId())
                .status(RecordEntity.RecordStatus.ACTIVE)
                .likes(0)
                .build();
    }

    // ─────────────────────────────────────────────
    // Patch Existing Entity (Update)
    // ─────────────────────────────────────────────
    public static void patchEntityFromRequest(
            RecordRequestModel request,
            RecordEntity entity
    ) {

        if (request.getTitle() != null) {
            entity.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
    }

    // ─────────────────────────────────────────────
    // Entity → Proto
    // ─────────────────────────────────────────────
    public static Record entityToProto(RecordEntity entity) {

        if (entity == null) {
            return Record.getDefaultInstance();
        }

        return Record.newBuilder()
                .setId(entity.getId().toString())
                .setTitle(entity.getTitle())
                .setDescription(entity.getDescription() == null ? "" : entity.getDescription())
                .setUserId(entity.getUserId().toString())
                .setStatus(entity.getStatus().name())
                .setLikes(entity.getLikes())
                .setCreatedAt(entity.getCreatedAt())
                .setUpdatedAt(entity.getUpdatedAt())
                .build();
    }

    // ─────────────────────────────────────────────
    // List<Entity> → List<Proto>
    // ─────────────────────────────────────────────
    public static List<Record> entityListToProto(List<RecordEntity> entities) {

        return entities.stream()
                .map(RecordMappers::entityToProto)
                .collect(Collectors.toList());
    }
}