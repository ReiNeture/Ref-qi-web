package com.ref.qi.game.secretrealm.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventTier {
    EARLY("初階事件"),
    MID("進階事件"),
    FINAL("終局事件");

    private final String displayName;
}