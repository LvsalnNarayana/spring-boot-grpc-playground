package com.playground.spring_boot_grpc_parent.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordResponseModel {

    private UUID id;

    private String title;

    private String description;

    private UUID userId;

    private String status;

    private long likes;

    private long createdAt;

    private long updatedAt;

}
