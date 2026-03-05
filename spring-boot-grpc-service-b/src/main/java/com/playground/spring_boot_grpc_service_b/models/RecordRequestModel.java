package com.playground.spring_boot_grpc_service_b.models;


import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class RecordRequestModel {

    private String title;
    private UUID userId;
    private String description;
}