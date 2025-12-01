package com.ref.qi.dto;

import java.time.Instant;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiResponse<T> {
    /** 請求追蹤 ID：與日誌對齊 */
    private final String requestId;

    /** 伺服器時間（ISO） */
    private final Instant serverTime;

    /** 業務資料主體 */
    private final T data;

    /** 可選的人類訊息（不作為錯誤碼） */
    private final String message;

    public static <T> ApiResponse<T> ok(String requestId, T data) {
        return ApiResponse.<T>builder()
                .requestId(requestId)
                .serverTime(Instant.now())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> okMsg(String requestId, T data, String message) {
        return ApiResponse.<T>builder()
                .requestId(requestId)
                .serverTime(Instant.now())
                .data(data)
                .message(message)
                .build();
    }
}