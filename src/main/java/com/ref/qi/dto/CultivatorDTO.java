package com.ref.qi.dto;

public record CultivatorDTO (
    Long id,
    String dcId,
    String rootType,
    String rootName,
    int rootPurity,
    String physique,
    String realm,
    long xpRequired,
    long cultivation
) {}