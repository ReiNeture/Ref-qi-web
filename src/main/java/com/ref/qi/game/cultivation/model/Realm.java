package com.ref.qi.game.cultivation.model;

import java.util.Optional;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Realm {

    // ───── 練氣十三層 ─────
    QI_1 ("練氣一層",   100, 1.00),
    QI_2 ("練氣二層",   130, 1.02),
    QI_3 ("練氣三層",   170, 1.04),
    QI_4 ("練氣四層",   220, 1.06),
    QI_5 ("練氣五層",   280, 1.08),
    QI_6 ("練氣六層",   360, 1.10),
    QI_7 ("練氣七層",   450, 1.12),
    QI_8 ("練氣八層",   560, 1.14),
    QI_9 ("練氣九層",   690, 1.16),
    QI_10("練氣十層",   840, 1.18),
    QI_11("練氣十一層", 1020, 1.20),
    QI_12("練氣十二層", 1230, 1.22),
    QI_13("練氣十三層", 1480, 1.24),

    // ───── 筑基 ─────
    FOUNDATION_EARLY ("築基初期",  2000, 1.30),
    FOUNDATION_MID   ("築基中期",  2600, 1.35),
    FOUNDATION_LATE  ("築基後期",  3400, 1.35),

    // ───── 結丹 ─────
    CORE_EARLY ("結丹初期",  4400, 1.50),
    CORE_MID   ("結丹中期",  5600, 1.55),
    CORE_LATE  ("結丹後期",  7200, 1.60),

    // ───── 元嬰 ─────
    NASCENT_EARLY ("元嬰初期",  9200, 1.70),
    NASCENT_MID   ("元嬰中期", 11800, 1.75),
    NASCENT_LATE  ("元嬰後期", 15100, 1.80),

    // ───── 化神 ─────
    DIVINE_EARLY ("化神初期", 19300, 1.95),
    DIVINE_MID   ("化神中期", 24700, 2.00),
    DIVINE_LATE  ("化神後期", 31600, 2.05),

    // ───── 煉虛 ─────
    VOID_EARLY ("煉虛初期", 40400, 2.20),
    VOID_MID   ("煉虛中期", 51600, 2.30),
    VOID_LATE  ("煉虛後期", 65900, 2.40),

    // ───── 合體 ─────
    INTEGRATION_EARLY ("合體初期",  84200, 2.55),
    INTEGRATION_MID   ("合體中期", 107000, 2.70),
    INTEGRATION_LATE  ("合體後期", 136000, 2.85),

    // ───── 大乘 ─────
    MAHAYANA_EARLY ("大乘初期", 173000, 3.00),
    MAHAYANA_MID   ("大乘中期", 220000, 3.20),
    MAHAYANA_LATE  ("大乘後期", 280000, 3.40);

    /** 境界名稱（顯示用） */
    private final String displayName;
    /** 當層升至下一層所需修為值 */
    private final long xpRequired;
    /** 修煉倍率加成（最終倍率，會與體質、靈根倍率相乘） */
    private final double qiRateBonus;

    public boolean isMax() {
        return this == MAHAYANA_LATE;
    }

    /** 是否為需要「突破」的大境界終層（抵達上限時要鎖住等待突破） */
    public boolean isBreakthroughGate() {
        return switch (this) {
            case QI_13,
                 FOUNDATION_LATE,
                 CORE_LATE,
                 NASCENT_LATE,
                 DIVINE_LATE,
                 VOID_LATE,
                 INTEGRATION_LATE,
                 MAHAYANA_LATE -> true;
            default -> false;
        };
    }

    public Realm next() {
        int i = this.ordinal() + 1;
        return (i < values().length) ? values()[i] : null;
    }
    
    public Realm previous() {
        int i = this.ordinal() - 1;
        return (i >= 0) ? values()[i] : null;
    }
    
    /**
     * 回傳「在此境界的進度比例」(0.0 ~ 1.0)。
     *
     * 修為是全局累積、不會歸零，所以當層比例用「當層區間」計算：
     *  - 區間下限 lower = 上一境界的 xpRequired（如果沒有上一層，則為 0）
     *  - 區間上限 upper = 此境界的 xpRequired
     *  - 進度 ratio = (current - lower) / (upper - lower)
     */
    public double progressOf(long currentCultivation) {
        long upper = this.xpRequired;
        long lower = Optional.ofNullable(previous())
                             .map(Realm::getXpRequired)
                             .orElse(0L);

        long span = Math.max(1L, upper - lower); // 避免除以 0
        long effective = currentCultivation - lower;

        if (effective <= 0) {
            return 0.0;
        }
        if (effective >= span) {
            return 1.0;
        }
        return (double) effective / (double) span;
    }
    
}