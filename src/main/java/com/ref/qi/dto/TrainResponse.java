package com.ref.qi.dto;

import java.time.Instant;

public record TrainResponse(
        long gainedXp, // 本次修為成長
        Instant cooldownUntil,
        double rnd,
        String placeName
) {}