package com.ref.qi.game.cultivation.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Physique {

    // ────── 凡體 ──────
    MORTAL_BODY("凡體", 1.00, 1, "普通"),

    // ────── 先天體質 ──────
    YUAN_YANG_BODY("元陽之體", 1.25, 2, "先天"),
    THREE_SUN_BODY("三陽之體", 1.80, 4, "先天"),
    INNATE_CHARM_BODY("天生媚體", 1.75, 4, "先天"),
    DRAGON_ROAR_BODY("龍吟之體", 1.50, 3, "先天"),
    JADE_PHOENIX_MARROW("通玉鳳髓之體", 1.85, 4, "先天"),
    INNATE_DAO_BODY("先天道體", 2.00, 4, "先天"),

    // ────── 妖獸體質 ──────
    REGEN_BODY("自癒之體", 1.40, 2, "妖獸"),
    IMMORTAL_BODY("不滅之體", 2.10, 4, "妖獸"),

    // ────── 五行體質 ──────
    GOLDEN_BODY("鍛金之體", 1.30, 2, "五行"),
    WOOD_SPIRIT_BODY("木靈之體", 1.30, 2, "五行"),
    WATER_SPIRIT_BODY("水靈之體", 1.30, 2, "五行"),
    FIRE_SPIRIT_BODY("火靈之體", 1.30, 2, "五行"),
    EARTH_SPIRIT_BODY("土靈之體", 1.30, 2, "五行"),
    FLAME_SPIRIT_BODY("炎靈之體", 1.70, 4, "五行"),

    // ────── 特殊體質 ──────
    NINE_SPIRIT_SWORD_BODY("九靈劍體", 2.20, 4, "特殊"),
    FIVE_ELEMENTS_BODY("五行之體", 2.50, 4, "特殊");

    /** 體質中文名稱 */
    private final String displayName;

    /** 練氣倍率（1.00=平凡） */
    private final double qiRate;

    /** 稀有度：1=普通, 2=稀有, 3=罕見, 4=傳說 */
    private final int rarity;

    /** 分類：凡體 / 先天 / 妖獸 / 五行 / 特殊 */
    private final String category;

    /** 是否為普通體質 */
    public boolean isNormal() {
        return rarity == 1;
    }

    /** 是否為傳說級 */
    public boolean isLegendary() {
        return rarity >= 4;
    }

}