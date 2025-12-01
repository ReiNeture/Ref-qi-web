package com.ref.qi.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.domain.Cultivator;
import com.ref.qi.dto.BreakthroughResponse;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.game.cultivation.model.Realm;
import com.ref.qi.game.cultivation.policy.BreakthroughPolicy;
import com.ref.qi.repo.CultivatorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BreakthroughService {

    private final CultivatorRepository cultivatorRepository;

    /**
     * 進行突破：
     * 1) 只能在「突破關卡層」且修為達門檻（Progress >= 55%）時嘗試。
     * 2) 成功：升至下一境界（如需要可額外決定修為重置規則）。
     * 3) 失敗：依 BreakthroughPolicy 定義的比例扣減修為。
     */
    @Transactional
    public BreakthroughResponse breakthrough() {
        String dcId = AuthUtils.dcId();

        Cultivator c = cultivatorRepository.findByPlayerDcId(dcId)
                .orElseThrow(() -> new BusinessException(BizError.NO_CULTIVATION_DATA));

        Realm realm = c.getRealm();
        long current = c.getCultivation();

        // 1. 已經是最高境界了，不能再突破
        if (realm.isMax() || realm.next() == null) {
            throw new BusinessException(BizError.BREAK_MAXED);
        }

        // 2. 不是突破關卡層（例如 QI_12 這種），直接擋
        if (!realm.isBreakthroughGate()) {
            throw new BusinessException(BizError.BREAK_NOT_GATE);
        }

        // 3. 修為比例 < 55% 時，不允許嘗試突破
        if (!BreakthroughPolicy.canAttemptBreakthrough(realm, current)) {
            throw new BusinessException(BizError.BREAK_NOT_READY);
        }

        // 4. 使用與 Preview 相同的成功率計算規則（含進度加成）
        int successRate = BreakthroughPolicy.computeSuccessRate(realm, current);
        boolean success = rollSuccess(successRate);

        long failCultivation = 0L;
        if (success) {
            applySuccess(c);
        } else {
            failCultivation = applyFailure(c);
        }

        cultivatorRepository.saveAndFlush(c);

        return new BreakthroughResponse(
                success,
                failCultivation
        );
    }

    /**
     * 擲骰：0~99 < successRate 視為成功。
     */
    private boolean rollSuccess(int successRate) {
        int dice = ThreadLocalRandom.current().nextInt(100); // 0~99
        return dice < successRate;
    }

    /**
     * 成功突破：升到下一境界。
     * 如需「修為歸零」或「保留部分溢出」可以在這裡統一改。
     */
    private void applySuccess(Cultivator c) {
        Realm next = c.getRealm().next();
        c.setRealm(next);
    }

    /**
     * 突破失敗：依照 BreakthroughPolicy.failPenalty 扣除修為。
     *
     * @return 本次被扣掉的修為量（給前端顯示用）
     */
    private long applyFailure(Cultivator c) {
        final Realm gate = c.getRealm();
        final double penaltyRate = BreakthroughPolicy.failPenalty(gate);

        final long original = c.getCultivation();
        final long reduced = (long) Math.floor(original * penaltyRate);

        final long remain = Math.max(0L, original - reduced);
        c.setCultivation(remain);

        return reduced;
    }
    
}