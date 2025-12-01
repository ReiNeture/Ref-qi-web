package com.ref.qi.game.cultivation.policy;

import java.util.Map;

import com.ref.qi.game.cultivation.model.Realm;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class BreakthroughPolicy {

	/** 突破最大成功率 */
    private static final int MAX_SUCCESS_RATE = 95; 
    /** 突破最大成功率加成 */
    private static final int MAX_PROGRESS_BONUS = 10; 
    /** 突破的最低修為比例門檻（55%） */
    private static final double GLOBAL_MIN_PROGRESS_RATIO = 0.55;
	
    private static final Map<Realm, Integer> SUCCESS = Map.of(
        Realm.QI_13,              80,
        Realm.FOUNDATION_LATE,    65,
        Realm.CORE_LATE,          55,
        Realm.NASCENT_LATE,       45,
        Realm.DIVINE_LATE,        35,
        Realm.VOID_LATE,          28,
        Realm.INTEGRATION_LATE,   20,
        Realm.MAHAYANA_LATE,      15
    );

    private static final Map<Realm, Double> PENALTY = Map.of(
        Realm.QI_13,              0.50,
        Realm.FOUNDATION_LATE,    0.1,
        Realm.CORE_LATE,          0.05,
        Realm.NASCENT_LATE,       0.05,
        Realm.DIVINE_LATE,        0.05,
        Realm.VOID_LATE,          0.05,
        Realm.INTEGRATION_LATE,   0.05,
        Realm.MAHAYANA_LATE,      0.05
    );

    public static int successRate(Realm r) {
        return SUCCESS.getOrDefault(r, 50);
    }

    public static double failPenalty(Realm r) {
        return PENALTY.getOrDefault(r, 0.20);
    }
    
    /**
     * 是否符合「可以嘗試突破」的前置條件：
     * 1. 必須是突破門檻層（isBreakthroughGate）
     * 2. 修為比例 >= 55%
     */
    public static boolean canAttemptBreakthrough(Realm realm, long currentCultivation) {
        if (!realm.isBreakthroughGate()) {
            return false;
        }
        double ratio = realm.progressOf(currentCultivation);
        return ratio >= GLOBAL_MIN_PROGRESS_RATIO;
    }
    
    public static int computeSuccessRate(Realm realm, long currentCultivation) {
        double ratio = realm.progressOf(currentCultivation);

        int baseRate = successRate(realm);
        int bonusFromProgress = (int) Math.round(ratio * MAX_PROGRESS_BONUS);

        int success = baseRate + bonusFromProgress;
        return clampSuccessRate(success);
    }

    private static int clampSuccessRate(int rate) {
        if (rate < 0) {
            return 0;
        }
        return Math.min(rate, MAX_SUCCESS_RATE);
    }
    
}