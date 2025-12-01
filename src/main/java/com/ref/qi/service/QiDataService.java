package com.ref.qi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.domain.Cultivator;
import com.ref.qi.dto.CultivatorDTO;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.repo.CultivatorRepository;
import com.ref.qi.repo.PlayerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QiDataService {

    private final PlayerRepository playerRepo;
    private final CultivatorRepository cultRepo;

    /**
     * 查詢當前使用者（dcId）的修仙資料
     */
    @Transactional(readOnly = true)
    public CultivatorDTO getCultivatorData() {
        String dcId = AuthUtils.dcId();

        Cultivator c = cultRepo.findByPlayerDcId(dcId)
                .orElseThrow(() -> new BusinessException(BizError.NO_CULTIVATION_DATA));

        return new CultivatorDTO(
                c.getId(),
                c.getPlayer().getDcId(),
                c.getRootType().name(),
                c.getRootType().getDisplayName(),
                c.getRootPurity(),
                c.getPhysique().getDisplayName(),
                c.getRealm().getDisplayName(),
                c.getRealm().getXpRequired(),
                c.getCultivation()
        );
    }
    
    /**
     * 刪除修仙資料
     */
    @Transactional
    public int deleteByDcId() {
        var player = playerRepo.findByDcId(AuthUtils.dcId()).orElse(null);
        
        if (player == null) {
        	throw new BusinessException(BizError.NO_CULTIVATION_DATA);
        }
        
        return cultRepo.deleteByPlayerId(player.getId());
    }
    
}