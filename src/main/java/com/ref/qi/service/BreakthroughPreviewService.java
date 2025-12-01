package com.ref.qi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.domain.Cultivator;
import com.ref.qi.dto.BreakthroughPreviewDTO;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.game.cultivation.model.Realm;
import com.ref.qi.game.cultivation.policy.BreakthroughPolicy;
import com.ref.qi.repo.CultivatorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BreakthroughPreviewService {

    private final CultivatorRepository cultivatorRepository;

    @Transactional(readOnly = true)
    public BreakthroughPreviewDTO preview() {
    	String id = AuthUtils.dcId();
        Cultivator cultivator = cultivatorRepository.findByPlayerDcId(id)
                .orElseThrow(() -> new BusinessException(BizError.NO_CULTIVATION_DATA));

        Realm realm = cultivator.getRealm();
        long current = cultivator.getCultivation();

        boolean canBreakthrough = BreakthroughPolicy.canAttemptBreakthrough(realm, current);
        int successRate = canBreakthrough
                ? BreakthroughPolicy.computeSuccessRate(realm, current)
                : 0;

        return new BreakthroughPreviewDTO(
                canBreakthrough,
                realm.getDisplayName(),
                current,
                realm.getXpRequired(),
                realm.progressOf(current),
                successRate
        );
    }
    
}