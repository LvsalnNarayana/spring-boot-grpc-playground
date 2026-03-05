package com.playground.spring_boot_grpc_parent.controller;

import lombok.NonNull;

import java.util.UUID;

public class BaseController {

    public UUID idConverter(@NonNull String userId) {

        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid UUID format: " + userId);
        }

    }
}