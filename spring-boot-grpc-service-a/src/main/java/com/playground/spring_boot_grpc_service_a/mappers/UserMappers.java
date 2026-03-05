package com.playground.spring_boot_grpc_service_a.mappers;

import com.example.servicea.proto.Address;
import com.example.servicea.proto.User;
import com.playground.spring_boot_grpc_service_a.entity.UserEntity;
import com.playground.spring_boot_grpc_service_a.models.UserRequestModel;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class UserMappers {

    private UserMappers() {
    }

    // ─────────────────────────────────────────────
    // Proto → UserRequestModel
    // ─────────────────────────────────────────────
    public static UserRequestModel protoToRequest(User proto) {

        UserRequestModel.UserRequestModelBuilder builder = UserRequestModel.builder();

        if (hasValue(proto.getUsername())) {
            builder.username(proto.getUsername());
        }

        if (hasValue(proto.getFirstName())) {
            builder.firstName(proto.getFirstName());
        }

        if (hasValue(proto.getLastName())) {
            builder.lastName(proto.getLastName());
        }

        if (hasValue(proto.getEmail())) {
            builder.email(proto.getEmail());
        }

        if (hasValue(proto.getPhoneNumber())) {
            builder.phoneNumber(proto.getPhoneNumber());
        }

        // boolean requires special handling
        if (proto.getActive()) {
            builder.active(true);
        }

        if (!proto.getRolesList().isEmpty()) {
            builder.roles(proto.getRolesList());
        }

        // Address handling
        Address protoAddress = proto.getAddress();

        if (protoAddress != null) {

            UserRequestModel.Address.AddressBuilder addressBuilder =
                    UserRequestModel.Address.builder();

            boolean hasAddressField = false;

            if (hasValue(protoAddress.getAddressLine1())) {
                addressBuilder.addressLine1(protoAddress.getAddressLine1());
                hasAddressField = true;
            }

            if (hasValue(protoAddress.getAddressLine2())) {
                addressBuilder.addressLine2(protoAddress.getAddressLine2());
                hasAddressField = true;
            }

            if (hasValue(protoAddress.getCity())) {
                addressBuilder.city(protoAddress.getCity());
                hasAddressField = true;
            }

            if (hasValue(protoAddress.getState())) {
                addressBuilder.state(protoAddress.getState());
                hasAddressField = true;
            }

            if (hasValue(protoAddress.getCountry())) {
                addressBuilder.country(protoAddress.getCountry());
                hasAddressField = true;
            }

            if (hasValue(protoAddress.getZipCode())) {
                addressBuilder.zipCode(protoAddress.getZipCode());
                hasAddressField = true;
            }

            if (hasAddressField) {
                builder.address(addressBuilder.build());
            }
        }

        return builder.build();
    }
    // ─────────────────────────────────────────────
    // UserRequestModel → Entity
    // ─────────────────────────────────────────────
    public static UserEntity requestToEntity(UserRequestModel request) {

        if (request == null) {
            throw new IllegalArgumentException("UserRequestModel cannot be null");
        }

        String normalizedEmail = normalize(request.getEmail());
        String normalizedUsername = normalize(request.getUsername());

        return UserEntity.builder()
                .username(normalizedUsername)
                .email(normalizedEmail)
                .firstName(trimOrNull(request.getFirstName()))
                .lastName(trimOrNull(request.getLastName()))
                .phoneNumber(trimOrNull(request.getPhoneNumber()))
                .active(request.isActive())
                .address(
                        request.getAddress() != null
                                ? UserEntity.Address.builder()
                                .addressLine1(trimOrNull(request.getAddress().getAddressLine1()))
                                .addressLine2(trimOrNull(request.getAddress().getAddressLine2()))
                                .city(trimOrNull(request.getAddress().getCity()))
                                .state(trimOrNull(request.getAddress().getState()))
                                .country(trimOrNull(request.getAddress().getCountry()))
                                .zipCode(trimOrNull(request.getAddress().getZipCode()))
                                .build()
                                : null
                )
                .roles(
                        request.getRoles() == null || request.getRoles().isEmpty()
                                ? List.of("USER")
                                : request.getRoles().stream()
                                .map(UserMappers::normalize)
                                .toList()
                )
                .build();
    }

    // ─────────────────────────────────────────────
    // Entity → Proto
    // ─────────────────────────────────────────────
    public static User entityToProto(UserEntity entity) {

        com.example.servicea.proto.Address addressProto =
                com.example.servicea.proto.Address.getDefaultInstance();

        if (entity.getAddress() != null) {
            addressProto =
                    com.example.servicea.proto.Address.newBuilder()
                            .setAddressLine1(nullSafe(entity.getAddress().getAddressLine1()))
                            .setAddressLine2(nullSafe(entity.getAddress().getAddressLine2()))
                            .setCity(nullSafe(entity.getAddress().getCity()))
                            .setState(nullSafe(entity.getAddress().getState()))
                            .setCountry(nullSafe(entity.getAddress().getCountry()))
                            .setZipCode(nullSafe(entity.getAddress().getZipCode()))
                            .build();
        }

        return User.newBuilder()
                .setId(entity.getId().toString())
                .setUsername(nullSafe(entity.getUsername()))
                .setEmail(nullSafe(entity.getEmail()))
                .setFirstName(nullSafe(entity.getFirstName()))
                .setLastName(nullSafe(entity.getLastName()))
                .setPhoneNumber(nullSafe(entity.getPhoneNumber()))
                .setActive(entity.isActive())
                .setCreatedAt(entity.getCreatedAt())
                .setUpdatedAt(entity.getUpdatedAt())
                .setAddress(addressProto)
                .addAllRoles(entity.getRoles() != null ? entity.getRoles() : List.of())
                .build();
    }

    // ─────────────────────────────────────────────
    // Patch Request & Entity
    // ─────────────────────────────────────────────
    public static void patchEntityFromRequest(UserRequestModel patch, UserEntity entity) {

        if (patch.getEmail() != null) {
            entity.setEmail(normalize(patch.getEmail()));
        }

        if (patch.getUsername() != null) {
            entity.setUsername(normalize(patch.getUsername()));
        }

        if (patch.getFirstName() != null) {
            entity.setFirstName(trimOrNull(patch.getFirstName()));
        }

        if (patch.getLastName() != null) {
            entity.setLastName(trimOrNull(patch.getLastName()));
        }

        if (patch.getPhoneNumber() != null) {
            entity.setPhoneNumber(trimOrNull(patch.getPhoneNumber()));
        }

        if (patch.getAddress() != null) {

            if (entity.getAddress() == null) {
                entity.setAddress(new UserEntity.Address());
            }

            UserEntity.Address addr = entity.getAddress();
            UserRequestModel.Address reqAddr = patch.getAddress();

            if (reqAddr.getAddressLine1() != null) {
                addr.setAddressLine1(trimOrNull(reqAddr.getAddressLine1()));
            }

            if (reqAddr.getAddressLine2() != null) {
                addr.setAddressLine2(trimOrNull(reqAddr.getAddressLine2()));
            }

            if (reqAddr.getCity() != null) {
                addr.setCity(trimOrNull(reqAddr.getCity()));
            }

            if (reqAddr.getState() != null) {
                addr.setState(trimOrNull(reqAddr.getState()));
            }

            if (reqAddr.getCountry() != null) {
                addr.setCountry(trimOrNull(reqAddr.getCountry()));
            }

            if (reqAddr.getZipCode() != null) {
                addr.setZipCode(trimOrNull(reqAddr.getZipCode()));
            }
        }

        if (patch.getRoles() != null && !patch.getRoles().isEmpty()) {
            entity.setRoles(
                    patch.getRoles().stream()
                            .map(UserMappers::normalize)
                            .toList()
            );
        }
    }

    // ─────────────────────────────────────────────
    // Optional: Proto ID → UUID
    // ─────────────────────────────────────────────
    public static UUID protoIdToUUID(String id) {
        return UUID.fromString(id);
    }

    // ─────────────────────────────────────────────
    // Helper Methods
    // ─────────────────────────────────────────────
    private static boolean isNonBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean patchString(String newValue,
                                       java.util.function.Consumer<String> setter,
                                       String currentValue) {

        if (newValue == null) {
            return false;
        }

        String cleaned = newValue.trim();

        if (cleaned.isEmpty() || Objects.equals(cleaned, currentValue)) {
            return false;
        }

        setter.accept(cleaned);
        return true;
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    private static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
    private static boolean hasValue(String value) {
        return value != null && !value.trim().isEmpty();
    }
}