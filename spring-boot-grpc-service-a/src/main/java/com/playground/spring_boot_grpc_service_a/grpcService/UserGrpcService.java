package com.playground.spring_boot_grpc_service_a.grpcService;

import com.example.servicea.proto.*;
import com.playground.spring_boot_grpc_service_a.entity.UserEntity;
import com.playground.spring_boot_grpc_service_a.mappers.UserMappers;
import com.playground.spring_boot_grpc_service_a.models.UserRequestModel;
import com.playground.spring_boot_grpc_service_a.service.interfaces.UserServiceInterface;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserServiceInterface userService;

    // ─────────────────────────────
    // CREATE
    // ─────────────────────────────
    @Override
    public void createUser(CreateUserRequest request,
                           StreamObserver<UserResponse> responseObserver) {

        try {
            UserRequestModel modelRequest =
                    UserMappers.protoToRequest(request.getUser());

            UserEntity entity =
                    userService.createUser(modelRequest);

            UserResponse response = UserResponse.newBuilder()
                    .setUser(UserMappers.entityToProto(entity))
                    .setMessage("Successfully Created User")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.ALREADY_EXISTS
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("Unexpected exception in createUser", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // GET
    // ─────────────────────────────
    @Override
    public void getUser(GetUserRequest request,
                        StreamObserver<UserResponse> responseObserver) {

        try {
            UUID userId = UUID.fromString(request.getId());

            UserEntity entity = userService.getUserById(userId);

            UserResponse response = UserResponse.newBuilder()
                    .setUser(UserMappers.entityToProto(entity))
                    .setMessage("User fetched successfully")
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
            log.error("Unexpected exception in getUser", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }

    // ─────────────────────────────
    // GET List
    // ─────────────────────────────
    @Override
    public void getUsers(GetUsersRequest request,
                         StreamObserver<UserListResponse> responseObserver) {

        try {

            var users = userService.getAllUsers();

            UserListResponse.Builder responseBuilder = UserListResponse.newBuilder();

            users.forEach(user ->
                    responseBuilder.addUsers(
                            UserMappers.entityToProto(user)
                    )
            );

            responseBuilder.setMessage("Users fetched successfully");

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception ex) {
            log.error("Unexpected exception in getUsers", ex);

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
    public void updateUser(UpdateUserRequest request,
                           StreamObserver<UserResponse> responseObserver) {

        try {
            UUID userId = UUID.fromString(request.getId());

            UserRequestModel patchRequest =
                    UserMappers.protoToRequest(request.getUser());

            UserEntity updated =
                    userService.updateUser(patchRequest, userId);

            UserResponse response = UserResponse.newBuilder()
                    .setUser(UserMappers.entityToProto(updated))
                    .setMessage("User updated successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (EntityNotFoundException ex) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception ex) {
            log.error("Unexpected exception in updateUser", ex);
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
    public void deleteUser(DeleteUserRequest request,
                           StreamObserver<DeleteResponse> responseObserver) {

        try {
            UUID userId = UUID.fromString(request.getId());

            String deleteResponse = userService.deleteUser(userId);

            DeleteResponse response = DeleteResponse.newBuilder()
                    .setMessage(deleteResponse)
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
            log.error("Unexpected exception in deleteUser", ex);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Unexpected error")
                            .asRuntimeException()
            );
        }
    }
}