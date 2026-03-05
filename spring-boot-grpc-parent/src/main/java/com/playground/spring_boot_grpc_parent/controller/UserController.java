package com.playground.spring_boot_grpc_parent.controller;

import com.example.servicea.proto.UpdateUserRequest;
import com.example.servicea.proto.User;
import com.example.servicea.proto.UserListResponse;
import com.example.servicea.proto.UserResponse;
import com.playground.spring_boot_grpc_parent.mappers.UserMappers;
import com.playground.spring_boot_grpc_parent.model.UserRequestModel;
import com.playground.spring_boot_grpc_parent.model.UserResponseModel;
import com.playground.spring_boot_grpc_parent.service.UserService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final UserService userService;

    @PostMapping
    public UserResponseModel createUser(
            @RequestBody @NonNull UserRequestModel request) {

        User protoUser = UserMappers.requestToProto(request);

        UserResponse response = userService.createUser(protoUser);

        return UserMappers.protoToResponse(response);
    }

    @GetMapping
    public List<UserResponseModel> getUsers() {

        UserListResponse response = userService.getUsers();

        return response.getUsersList()
                .stream()
                .map(user ->
                        UserMappers.protoToResponse(
                                UserResponse.newBuilder()
                                        .setUser(user)
                                        .build()))
                .toList();
    }

    @GetMapping("/{userId}")
    public UserResponseModel getUserById(@PathVariable String userId) {

        UUID id = idConverter(userId);

        UserResponse response = userService.getUser(id.toString());

        return UserMappers.protoToResponse(response);
    }

    @PutMapping("/{userId}")
    public UserResponseModel updateUser(
            @RequestBody @NonNull UserRequestModel request,
            @PathVariable String userId) {

        UUID id = idConverter(userId);
        UpdateUserRequest protoRequest =
                UserMappers.updateRequestToProto(id.toString(), request);

        UserResponse response = userService.updateUser(protoRequest);

        return UserMappers.protoToResponse(response);
    }

    @DeleteMapping("/{userId}")
    public String deleteUser(@PathVariable String userId) {

        UUID id = idConverter(userId);

        return userService.deleteUser(id.toString()).getMessage();


    }
}