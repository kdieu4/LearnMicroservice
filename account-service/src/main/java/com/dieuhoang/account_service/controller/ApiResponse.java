package com.dieuhoang.account_service.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.core.util.Json;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApiResponse {
    int status;
    String message;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Object data;

    private void writeObject(ObjectOutputStream stream) throws Exception {
        stream.defaultWriteObject();
    }

    private void readObject(ObjectInputStream stream) throws Exception {
        stream.defaultReadObject();
    }

}
