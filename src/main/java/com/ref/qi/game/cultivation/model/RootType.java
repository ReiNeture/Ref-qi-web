package com.ref.qi.game.cultivation.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RootType {

	DARKS("隱暗靈根", 1000),
	
    GOLD("金靈根", 200),
    WOOD("木靈根", 200),
    WATER("水靈根", 200),
    FIRE("火靈根", 200),
    EARTH("土靈根", 200),
    
    THUNDER("雷靈根", 160),
    ICE("冰靈根", 160),
    WIND("風靈根", 160),
    DARK("暗靈根", 160),
    
    REAL("真靈根", 70),
	FAKE("偽靈根", 10);

    private final String displayName;
    private final int basePower;
    
}