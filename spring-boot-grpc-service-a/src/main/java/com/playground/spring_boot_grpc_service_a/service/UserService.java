package com.playground.spring_boot_grpc_service_a.service;


import com.playground.spring_boot_grpc_service_a.entity.UserEntity;
import com.playground.spring_boot_grpc_service_a.mappers.UserMappers;
import com.playground.spring_boot_grpc_service_a.models.UserRequestModel;
import com.playground.spring_boot_grpc_service_a.repository.UserRepository;
import com.playground.spring_boot_grpc_service_a.service.interfaces.UserServiceInterface;
import jakarta.persistence.EntityNotFoundException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends BaseService implements UserServiceInterface {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserEntity getUserById(@NonNull UUID userId) {
        UserEntity entity = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User Not Found"));

        // Explicitly initialize lazy collection
        Hibernate.initialize(entity.getRoles());
        return entity;

    }

    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> getAllUsers() {

        List<UserEntity> users = userRepository.findAll();

        users.forEach(user -> Hibernate.initialize(user.getRoles()));

        return users;
    }

    @Override
    @Transactional
    public UserEntity createUser(@NonNull UserRequestModel userRequestModel) {
        log.info("Created User");
        UserEntity newUserEntity = UserMappers.requestToEntity(userRequestModel);
        try {
            return userRepository.save(newUserEntity);

        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Username or Email already exists");
        }
    }

    @Override
    @Transactional
    public UserEntity updateUser(@NonNull UserRequestModel patch, @NonNull UUID userId) {
        UserEntity dbUserResponse = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User Not Found"));
        Hibernate.initialize(dbUserResponse.getRoles());
        if (patch.getEmail() != null) {
            String normalizedEmail = patch.getEmail().trim().toLowerCase();
            if (userRepository.existsByEmailAndIdNot(normalizedEmail, userId)) {
                throw new IllegalArgumentException("User With Email Already Exists");
            }
        }
        if (patch.getUsername() != null) {
            String normalizedUsername = patch.getUsername().trim().toLowerCase();
            if (userRepository.existsByUsernameAndIdNot(normalizedUsername, userId)) {
                throw new IllegalArgumentException("User With Username Already Exists");
            }
        }
        UserMappers.patchEntityFromRequest(patch, dbUserResponse);
        return dbUserResponse;
    }

    @Override
    public String deleteUser(@NonNull UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User Not Found"));

        userRepository.delete(user);
        return "User deleted {userId} Successfully";
    }

}