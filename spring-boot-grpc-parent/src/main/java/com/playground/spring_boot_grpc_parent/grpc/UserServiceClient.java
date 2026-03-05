package com.playground.spring_boot_grpc_parent.grpc;

import com.example.servicea.proto.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class UserServiceClient {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    public UserResponse createUser(User user) {
        CreateUserRequest request = CreateUserRequest
                .newBuilder()
                .setUser(user)
                .build();

        return userServiceStub.createUser(request);
    }

    public UserResponse getUser(String userId) {
        GetUserRequest request = GetUserRequest
                .newBuilder()
                .setId(userId)
                .build();

        return userServiceStub.getUser(request);
    }

    public UserListResponse getUsers() {
        GetUsersRequest request = GetUsersRequest
                .newBuilder()
                .build();

        return userServiceStub.getUsers(request);
    }

    public UserResponse updateUser(UpdateUserRequest request) {
        return userServiceStub.updateUser(request);
    }

    public DeleteResponse deleteUser(String userId) {
        DeleteUserRequest request = DeleteUserRequest
                .newBuilder()
                .setId(userId)
                .build();

        return userServiceStub.deleteUser(request);
    }
}