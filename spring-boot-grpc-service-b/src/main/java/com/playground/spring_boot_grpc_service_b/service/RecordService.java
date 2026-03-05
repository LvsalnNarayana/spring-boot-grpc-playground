package com.playground.spring_boot_grpc_service_b.service;

import com.playground.spring_boot_grpc_service_b.entity.RecordEntity;
import com.playground.spring_boot_grpc_service_b.mappers.RecordMappers;
import com.playground.spring_boot_grpc_service_b.models.RecordRequestModel;
import com.playground.spring_boot_grpc_service_b.repository.RecordRepository;
import com.playground.spring_boot_grpc_service_b.service.interfaces.RecordServiceInterface;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecordService extends BaseService implements RecordServiceInterface {

    private final RecordRepository recordRepository;

    // ─────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────
    @Override
    @Transactional
    public RecordEntity createRecord(RecordRequestModel request) {

        RecordEntity entity = RecordMappers.requestToEntity(request);

        return recordRepository.save(entity);
    }

    // ─────────────────────────────────────────────
    // GET
    // ─────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public RecordEntity getRecordById(UUID recordId) {

        return recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Record Not Found"));
    }

    // ─────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────
    @Override
    @Transactional
    public RecordEntity updateRecordById(UUID recordId,
                                         RecordRequestModel request) {

        RecordEntity entity = getRecordById(recordId);

        RecordMappers.patchEntityFromRequest(request, entity);

        return recordRepository.save(entity);
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────
    @Override
    @Transactional
    public String deleteRecordById(UUID recordId) {

        RecordEntity entity = getRecordById(recordId);

        recordRepository.delete(entity);
        return "Record ${recordId} Deleted Successfully";
    }

    // ─────────────────────────────────────────────
    // GET USER RECORDS
    // ─────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public List<RecordEntity> getUserRecords(UUID userId) {

        return recordRepository.findByUserId(userId);
    }

    // ─────────────────────────────────────────────
    // LIKE (Concurrency Safe with Retry)
    // ─────────────────────────────────────────────
    @Override
    @Transactional
    public RecordEntity likeRecord(UUID recordId, UUID userId) {

        int attempts = 0;
        int maxAttempts = 3;

        while (true) {
            try {
                RecordEntity entity = getRecordById(recordId);

                entity.setLikes(entity.getLikes() + 1);

                return recordRepository.save(entity);

            } catch (OptimisticLockingFailureException ex) {
                attempts++;
                if (attempts >= maxAttempts) {
                    throw ex;
                }
            }
        }
    }

    // ─────────────────────────────────────────────
    // UNLIKE
    // ─────────────────────────────────────────────
    @Override
    @Transactional
    public RecordEntity unlikeRecord(UUID recordId, UUID userId) {

        int attempts = 0;
        int maxAttempts = 3;

        while (true) {
            try {
                RecordEntity entity = getRecordById(recordId);

                if (entity.getLikes() > 0) {
                    entity.setLikes(entity.getLikes() - 1);
                }

                return recordRepository.save(entity);

            } catch (OptimisticLockingFailureException ex) {
                attempts++;
                if (attempts >= maxAttempts) {
                    throw ex;
                }
            }
        }
    }
}