package com.playground.spring_boot_grpc_parent.service;

import com.example.servicea.proto.*;
import com.playground.spring_boot_grpc_parent.grpc.UserServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserServiceClient userServiceClient;

    public UserResponse createUser(User user) {
        return userServiceClient.createUser(user);
    }

    public UserResponse getUser(String userId) {
        return userServiceClient.getUser(userId);
    }

    public UserListResponse getUsers() {
        return userServiceClient.getUsers();
    }

    public UserResponse updateUser(UpdateUserRequest request) {
        return userServiceClient.updateUser(request);
    }

    public DeleteResponse deleteUser(String userId) {
        return userServiceClient.deleteUser(userId);
    }
}