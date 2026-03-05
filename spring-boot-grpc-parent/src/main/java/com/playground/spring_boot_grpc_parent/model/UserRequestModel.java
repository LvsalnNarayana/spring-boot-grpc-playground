package com.playground.spring_boot_grpc_parent.model;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestModel {

    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;

    @Builder.Default
    private boolean active = true;

    private Address address;

    @Builder.Default
    private List<String> roles = new ArrayList<>(List.of("USER"));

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