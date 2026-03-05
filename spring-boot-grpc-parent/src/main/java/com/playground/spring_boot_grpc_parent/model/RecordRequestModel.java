package com.playground.spring_boot_grpc_parent.model;


import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class RecordRequestModel {

    private String title;
    private String userId;
    private String description;
}