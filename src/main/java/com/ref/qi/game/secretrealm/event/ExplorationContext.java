package com.ref.qi.game.secretrealm.event;

import java.security.SecureRandom;

import com.ref.qi.domain.Cultivator;
import com.ref.qi.domain.RealmExploration;
import com.ref.qi.game.secretrealm.model.SecretRealmCode;

import lombok.Builder;
import lombok.Getter;

/**
 * 探索事件執行時可用的上下文
 */
@Builder
@Getter
public class ExplorationContext {

    private final Cultivator cultivator;
    private final RealmExploration exploration;
    private final SecretRealmCode realmCode;
    private final SecureRandom random;
}
