package com.playground.spring_boot_grpc_parent.mappers;

import com.example.servicea.proto.Address;
import com.example.servicea.proto.UpdateUserRequest;
import com.example.servicea.proto.User;
import com.example.servicea.proto.UserResponse;
import com.playground.spring_boot_grpc_parent.model.UserRequestModel;
import com.playground.spring_boot_grpc_parent.model.UserResponseModel;

import java.util.UUID;

public class UserMappers {

    private UserMappers() {
    }

    // REST → Proto (CREATE)
    public static User requestToProto(UserRequestModel request) {

        User.Builder userBuilder = User.newBuilder();

        if (request.getUsername() != null) {
            userBuilder.setUsername(request.getUsername());
        }

        if (request.getFirstName() != null) {
            userBuilder.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            userBuilder.setLastName(request.getLastName());
        }

        if (request.getEmail() != null) {
            userBuilder.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            userBuilder.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            userBuilder.addAllRoles(request.getRoles());
        }

        if (request.getAddress() != null) {

            Address.Builder addressBuilder = Address.newBuilder();

            if (request.getAddress().getAddressLine1() != null) {
                addressBuilder.setAddressLine1(request.getAddress().getAddressLine1());
            }

            if (request.getAddress().getAddressLine2() != null) {
                addressBuilder.setAddressLine2(request.getAddress().getAddressLine2());
            }

            if (request.getAddress().getCity() != null) {
                addressBuilder.setCity(request.getAddress().getCity());
            }

            if (request.getAddress().getState() != null) {
                addressBuilder.setState(request.getAddress().getState());
            }

            if (request.getAddress().getCountry() != null) {
                addressBuilder.setCountry(request.getAddress().getCountry());
            }

            if (request.getAddress().getZipCode() != null) {
                addressBuilder.setZipCode(request.getAddress().getZipCode());
            }

            userBuilder.setAddress(addressBuilder.build());
        }

        return userBuilder.build();
    }

    // REST → Proto (UPDATE)
    public static UpdateUserRequest updateRequestToProto(
            String userId,
            UserRequestModel request) {

        User user = requestToProto(request);

        return UpdateUserRequest.newBuilder()
                .setId(userId)
                .setUser(user)
                .build();
    }

    // Proto → REST
    public static UserResponseModel protoToResponse(UserResponse response) {

        User protoUser = response.getUser();

        UserResponseModel model = new UserResponseModel();

        model.setId(UUID.fromString(protoUser.getId()));
        model.setUsername(protoUser.getUsername());
        model.setFirstName(protoUser.getFirstName());
        model.setLastName(protoUser.getLastName());
        model.setEmail(protoUser.getEmail());
        model.setPhoneNumber(protoUser.getPhoneNumber());
        model.setActive(protoUser.getActive());
        model.setCreatedAt(protoUser.getCreatedAt());
        model.setUpdatedAt(protoUser.getUpdatedAt());
        model.setRoles(protoUser.getRolesList());

        if (protoUser.hasAddress()) {

            UserResponseModel.Address address =
                    UserResponseModel.Address.builder()
                            .addressLine1(protoUser.getAddress().getAddressLine1())
                            .addressLine2(protoUser.getAddress().getAddressLine2())
                            .city(protoUser.getAddress().getCity())
                            .state(protoUser.getAddress().getState())
                            .country(protoUser.getAddress().getCountry())
                            .zipCode(protoUser.getAddress().getZipCode())
                            .build();

            model.setAddress(address);
        }

        return model;
    }
}