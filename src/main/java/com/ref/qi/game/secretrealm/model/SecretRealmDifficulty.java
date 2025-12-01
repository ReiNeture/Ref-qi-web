package com.ref.qi.game.secretrealm.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SecretRealmDifficulty {
    EASY("簡單"),
    NORMAL("中等"),
    HARD("困難"),
    GOD("神級");

    private final String displayName;
}