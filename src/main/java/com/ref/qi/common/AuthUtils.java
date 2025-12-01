package com.ref.qi.common;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class AuthUtils {
	
    public static String dcId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;

        Object details = auth.getDetails();
        if (details instanceof Jwt jwt) {
            String dcId = jwt.getClaimAsString("dc_id");
            return (dcId != null && !dcId.isBlank()) ? dcId : jwt.getSubject();
        }
        
        return auth.getName();
    }
    
}