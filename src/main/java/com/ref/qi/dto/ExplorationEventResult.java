package com.ref.qi.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * 單次探索事件的結果（回傳給前端 / Discord Bot 使用的資料）
 */
@Builder
@Getter
public class ExplorationEventResult {

    /**
     * 人類可讀的事件描述文字
     */
    private final String description;

    /**
     * 此次獲得的修為（可為負）
     */
    private final long cultivationDelta;

    /**
     * 此次探索進度提升（純顯示用，可與實際 exploration.progress 變化不同）
     */
    private final int progressDelta;

    /**
     * 事件是否導致角色死亡（未來可擴充）
     */
    private final boolean dead;

    // 之後要加「靈石變化 / 掉落物」可以再加欄位
}