package com.playground.spring_boot_grpc_parent.model;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseModel {

    private UUID id;

    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;

    private boolean active;

    private long createdAt;
    private long updatedAt;

    private Address address;

    private List<String> roles;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Address {

        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String country;
        private String zipCode;
    }
}