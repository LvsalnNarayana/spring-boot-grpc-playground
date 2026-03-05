package com.playground.spring_boot_grpc_service_a.service.interfaces;

import com.playground.spring_boot_grpc_service_a.entity.UserEntity;
import com.playground.spring_boot_grpc_service_a.models.UserRequestModel;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface UserServiceInterface {

    // ───────────────────────────────────────────────
    // Helper Methods
    // ───────────────────────────────────────────────


    UserEntity getUserById(@NonNull UUID userId);

    List<UserEntity> getAllUsers();

    UserEntity createUser(@NonNull UserRequestModel userRequestModel);

    UserEntity updateUser(@NonNull UserRequestModel patch, @NonNull UUID userId);

    String deleteUser(@NonNull UUID userId);


}
