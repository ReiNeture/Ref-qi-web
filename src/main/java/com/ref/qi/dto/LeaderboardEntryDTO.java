package com.ref.qi.dto;

public record LeaderboardEntryDTO(
        int rank,               // 排名（1-based）
        String dcId,            // Discord 使用者 ID
        String physiqueName,    // 體質中文名稱（Physique.displayName）
        String rootTypeName,    // 靈根中文名稱（RootType.displayName）
        String realmName,       // 境界中文名稱（Realm.displayName）
        long cultivation        // 修為
) {}