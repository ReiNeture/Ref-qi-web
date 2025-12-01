package com.ref.qi.dto;

public record BreakthroughPreviewDTO(
        boolean canBreakthrough,
        String realmName,
        long currentCultivation,
        long maxCultivation,
        double progressRatio,
        int successRate
) {}