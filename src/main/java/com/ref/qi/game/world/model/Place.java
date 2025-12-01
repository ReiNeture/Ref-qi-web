package com.ref.qi.game.world.model;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Place {
    SECLUDED_COURTYARD("清幽小院", 1.00),
    BAMBOO_GROVE("竹林靜修", 1.00),
    SPIRIT_SPRING("靈泉谷畔", 1.00),
    MOON_ALTAR("望月祭台", 1.00);

    private final String displayName;
    private final double multiplier;
    
    public static List<Map<String, String>> optionProps() {
        return Arrays.stream(values())
                .map(p -> Map.of("code", p.name(), "name", p.getDisplayName()))
                .toList();
    }

    public static String optionLine() {
        return Arrays.stream(values())
                .map(p -> p.name() + "（" + p.getDisplayName() + "）")
                .collect(Collectors.joining("、"));
    }
}