package com.ref.qi.game.secretrealm.event;

import com.ref.qi.dto.ExplorationEventResult;

public interface SecretRealmEventHandler {
    ExplorationEventResult handle(ExplorationContext context);
}