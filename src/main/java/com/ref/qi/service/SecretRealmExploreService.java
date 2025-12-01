package com.ref.qi.service;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ref.qi.domain.Cultivator;
import com.ref.qi.domain.RealmExploration;
import com.ref.qi.dto.ExplorationEventResult;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.game.secretrealm.event.ExplorationContext;
import com.ref.qi.game.secretrealm.event.SecretRealmEventHandler;
import com.ref.qi.game.secretrealm.event.SecretRealmEventRegistry;
import com.ref.qi.game.secretrealm.model.EventTier;
import com.ref.qi.game.secretrealm.model.SecretRealmCode;
import com.ref.qi.repo.CultivatorRepository;
import com.ref.qi.repo.RealmExplorationRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SecretRealmExploreService {

    private static final SecureRandom RNG = new SecureRandom();

    private final CultivatorRepository cultivatorRepository;
    private final RealmExplorationRepository explorationRepository;
    private final SecretRealmEventRegistry eventRegistry;

    /**
     * 玩家在指定秘境中進行一次探索
     */
    @Transactional
    public ExplorationEventResult explore(String dcId, SecretRealmCode realmCode) {

        Cultivator cultivator = cultivatorRepository.findByPlayerDcId(dcId)
                .orElseThrow(() -> new BusinessException(BizError.NO_CULTIVATION_DATA));

        // 1) 檢查境界是否達到秘境門檻
        SecretRealmCode meta = realmCode;
        if (cultivator.getRealm().ordinal() < meta.getMinRealm().ordinal()) {
            throw new BusinessException(BizError.REALM_TOO_LOW_FOR_SECRET_REALM);
        }

        // 2) 取得或建立探索進度
        RealmExploration exploration = explorationRepository
                .findByCultivatorIdAndRealmCode(cultivator.getId(), realmCode)
                .orElseGet(() -> {
                    RealmExploration e = new RealmExploration();
                    e.setCultivator(cultivator);
                    e.setRealmCode(realmCode);
                    e.setProgress(0);
                    e.setAttempts(0);
                    return explorationRepository.save(e);
                });

        exploration.increaseAttempts();

        int progress = exploration.getProgress();

        // 3) 依探索度決定可用事件 Tier
        List<EventTier> tiers = resolveAvailableTiers(progress);

        List<SecretRealmEventHandler> candidates =
                eventRegistry.getHandlers(realmCode, tiers);

        // 4) 隨機挑一個事件
        SecretRealmEventHandler handler = randomPick(candidates);

        ExplorationContext ctx = ExplorationContext.builder()
                .cultivator(cultivator)
                .exploration(exploration)
                .realmCode(realmCode)
                .random(RNG)
                .build();

        // 5) 執行事件邏輯
        ExplorationEventResult result = handler.handle(ctx);

        return result;
    }

    private List<EventTier> resolveAvailableTiers(int progress) {
        if (progress >= 100) {
            return List.of(EventTier.EARLY, EventTier.MID, EventTier.FINAL);
        }
        if (progress >= 50) {
            return List.of(EventTier.EARLY, EventTier.MID);
        }
        return List.of(EventTier.EARLY);
    }

    private SecretRealmEventHandler randomPick(List<SecretRealmEventHandler> candidates) {
        int idx = RNG.nextInt(candidates.size());
        return candidates.get(idx);
    }
    
}
