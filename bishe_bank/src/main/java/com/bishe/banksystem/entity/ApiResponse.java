package com.bishe.banksystem.entity;

import lombok.Data;

import java.util.UUID;

@Data
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;
    private String traceId;

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(ApiCode.SUCCESS);
        response.setMessage("ok");
        response.setData(data);
        response.setTraceId(UUID.randomUUID().toString());
        return response;
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(null);
        response.setTraceId(UUID.randomUUID().toString());
        return response;
    }
}

