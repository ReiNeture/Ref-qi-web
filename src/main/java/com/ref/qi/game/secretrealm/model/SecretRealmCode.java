package com.ref.qi.game.secretrealm.model;

import com.ref.qi.game.cultivation.model.Realm;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SecretRealmCode {

    /**
     * 古遺跡（入門型秘境，練氣五層以上可進）
     */
    ANCIENT_RUINS(
            "ANCIENT_RUINS",
            "古遺跡",
            Realm.QI_5,
            SecretRealmDifficulty.EASY
    ),

    /**
     * 妖霧密林（危險秘境，元嬰初期以上可進）
     */
    DEMON_MIST_FOREST(
            "DEMON_MIST_FOREST",
            "妖霧密林",
            Realm.NASCENT_EARLY,
            SecretRealmDifficulty.HARD
    );

    private final String code;
    private final String displayName;
    private final Realm minRealm;
    private final SecretRealmDifficulty difficulty;
}