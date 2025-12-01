package com.ref.qi.game.secretrealm.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.stereotype.Component;

import com.ref.qi.game.secretrealm.model.EventTier;
import com.ref.qi.game.secretrealm.model.SecretRealmCode;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface SecretRealmEvent {
    SecretRealmCode realm();
    EventTier tier();
}