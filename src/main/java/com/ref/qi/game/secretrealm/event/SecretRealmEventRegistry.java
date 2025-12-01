package com.ref.qi.game.secretrealm.event;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.ref.qi.game.secretrealm.model.EventTier;
import com.ref.qi.game.secretrealm.model.SecretRealmCode;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class SecretRealmEventRegistry {

    private final Map<SecretRealmCode, Map<EventTier, List<SecretRealmEventHandler>>> index
            = new EnumMap<>(SecretRealmCode.class);

    public SecretRealmEventRegistry(ApplicationContext ctx) {

        Map<String, Object> beans = ctx.getBeansWithAnnotation(SecretRealmEvent.class);

        for (Object bean : beans.values()) {
            if (!(bean instanceof SecretRealmEventHandler handler)) {
                continue;
            }

            SecretRealmEvent ann = bean.getClass().getAnnotation(SecretRealmEvent.class);
            SecretRealmCode realm = ann.realm();
            EventTier tier = ann.tier();

            index
                .computeIfAbsent(realm, r -> new EnumMap<>(EventTier.class))
                .computeIfAbsent(tier, t -> new ArrayList<>())
                .add(handler);

            log.info("註冊事件: {} / tier={} / handler={}",
                    realm.name(), tier.name(), bean.getClass().getSimpleName());
        }
    }

    public List<SecretRealmEventHandler> getHandlers(SecretRealmCode realm, Collection<EventTier> tiers) {
        Map<EventTier, List<SecretRealmEventHandler>> byTier = index.getOrDefault(realm, Map.of());

        return tiers.stream()
                .map(t -> byTier.getOrDefault(t, List.of()))
                .flatMap(Collection::stream)
                .toList();
    }
}