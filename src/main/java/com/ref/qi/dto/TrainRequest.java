package com.ref.qi.dto;


import jakarta.validation.constraints.NotNull;

public record TrainRequest(
        @NotNull String place
) {}