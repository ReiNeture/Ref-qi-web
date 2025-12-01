package com.ref.qi.dto;

public record BreakthroughResponse(
        boolean success,
        long deCultivation      // 失敗減少的修為
) {}