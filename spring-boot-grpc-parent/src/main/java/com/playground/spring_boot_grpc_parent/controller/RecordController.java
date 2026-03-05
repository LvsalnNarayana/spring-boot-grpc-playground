package com.playground.spring_boot_grpc_parent.controller;

import com.example.serviceb.proto.*;
import com.playground.spring_boot_grpc_parent.mappers.RecordMappers;
import com.playground.spring_boot_grpc_parent.model.RecordRequestModel;
import com.playground.spring_boot_grpc_parent.model.RecordResponseModel;
import com.playground.spring_boot_grpc_parent.service.RecordService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/record")
@RequiredArgsConstructor
public class RecordController extends BaseController {

    private final RecordService recordService;

    @GetMapping
    public List<RecordResponseModel> getRecordsByUser(@RequestParam String userId) {

        UUID id = idConverter(userId);

        RecordListResponse response =
                recordService.getUserRecords(id.toString());

        return response.getRecordsList()
                .stream()
                .map(record ->
                        RecordMappers.protoToResponse(
                                RecordResponse.newBuilder()
                                        .setRecord(record)
                                        .build()))
                .toList();
    }

    @PostMapping
    public RecordResponseModel createRecord(
            @RequestBody @NonNull RecordRequestModel recordRequestModel) {

        UUID userId = idConverter(recordRequestModel.getUserId());

        CreateRecordRequest request =
                RecordMappers.requestToCreateProto(
                        recordRequestModel,
                        userId.toString());

        RecordResponse response =
                recordService.createRecord(request);

        return RecordMappers.protoToResponse(response);
    }

    @GetMapping("/{recordId}")
    public RecordResponseModel getRecordById(
            @PathVariable @NonNull String recordId) {

        UUID id = idConverter(recordId);

        RecordResponse response =
                recordService.getRecord(id.toString());

        return RecordMappers.protoToResponse(response);
    }

    @PutMapping("/{recordId}")
    public RecordResponseModel updateRecordById(
            @RequestBody RecordRequestModel updatePatch,
            @PathVariable @NonNull String recordId) {

        UUID id = idConverter(recordId);

        UpdateRecordRequest request =
                RecordMappers.requestToUpdateProto(
                        updatePatch,
                        id.toString());

        RecordResponse response =
                recordService.updateRecord(request);

        return RecordMappers.protoToResponse(response);
    }

    @DeleteMapping("/{recordId}")
    public String deleteRecord(@PathVariable @NonNull String recordId) {

        UUID id = idConverter(recordId);

        DeleteRecordResponse response =
                recordService.deleteRecord(id.toString());

        return response.getMessage();
    }

    @PostMapping("/{recordId}/like")
    public RecordResponseModel likeRecord(
            @PathVariable @NonNull String recordId,
            @RequestParam String userId) {

        RecordResponse response =
                recordService.likeRecord(recordId, userId);

        return RecordMappers.protoToResponse(response);
    }


    @PostMapping("/{recordId}/unlike")
    public RecordResponseModel unlikeRecord(
            @PathVariable @NonNull String recordId,
            @RequestParam String userId) {

        RecordResponse response =
                recordService.unlikeRecord(recordId, userId);

        return RecordMappers.protoToResponse(response);
    }
}