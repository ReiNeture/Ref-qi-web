package com.ref.qi.exception;

public enum BizError {
    ALREADY_IDENTIFIED("你已經鑑定過靈根了"),
    NO_CULTIVATION_DATA("你還沒有修仙"),
    COOLDOWN_ACTIVE("冷卻中，尚不可修煉"),
    NO_CULTIVATION_REQUIRED("你已無需修煉"),
    NO_TRAIN_PLACE("未選擇修練地點"),
    INVALID_TRAIN_PLACE("無效的修練地點"),
    INSUFFICIENT_QI("靈氣不足"),
    BREAK_MAXED("已達最終境界"),
    BREAK_NOT_GATE("境界還無法突破"),
    BREAK_NOT_READY("修為尚未圓滿"),
    PLAYER_NOT_FOUND("查無此玩家"),
    REALM_TOO_LOW_FOR_SECRET_REALM("目前境界無法挑戰秘境"),
    INTERNAL_ERROR("系統忙碌，稍後再試喵~");

    private final String defaultMessage;
    BizError(String defaultMessage) { this.defaultMessage = defaultMessage; }
    public String defaultMessage() { return defaultMessage; }
}