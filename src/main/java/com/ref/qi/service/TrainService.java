package com.ref.qi.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.domain.Cultivator;
import com.ref.qi.dto.TrainResponse;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.game.cultivation.model.Physique;
import com.ref.qi.game.cultivation.model.Realm;
import com.ref.qi.game.cultivation.model.RootType;
import com.ref.qi.game.world.model.Place;
import com.ref.qi.repo.CultivatorRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class TrainService {
	
    private static final SecureRandom RNG = new SecureRandom();
    
    /** 系統經驗倍率（管理員可調）：預設 1.0 */
    @Value("${train.exp-multiplier:1.0}")
    private double systemXpMultiplier = 1.0;

    /** 修練冷卻：預設 30 分鐘 */
//    private Duration COOLDOWN = Duration.ofMinutes(30);
    private Duration COOLDOWN = Duration.ofSeconds(5);
    
    private final CultivatorRepository cultivatorRepo;

    @Transactional
    public TrainResponse train(String szPlace) {
    	String dcId = AuthUtils.dcId();
        Cultivator c = cultivatorRepo.findByPlayerDcId(dcId)
        		.orElseThrow(() -> new BusinessException(BizError.NO_CULTIVATION_DATA));
        
        this.vaildTrainInput(c, szPlace);
        
        Instant now = Instant.now();
        var place = Place.valueOf(szPlace);
        
        // 計算本次獲得修為
        long before = c.getCultivation();
        double rnd = computeDeltaXp(c, place);

        c.setCooldownUntil(now.plus(COOLDOWN));
        c.setLastTickAt(now);

        cultivatorRepo.save(c);

        return new TrainResponse(
        		c.getCultivation() - before,
                c.getCooldownUntil(),
                rnd,
                place.getDisplayName()
        );
    }

    private void vaildTrainInput(Cultivator c, String szPlace) {
        // 地點
        try {
            Place.valueOf(szPlace.trim());
        } catch (IllegalArgumentException ex) {
            String msg = "⛔ 無效的修練地點代號：「" + szPlace + "」。可用清單：\n" + Place.optionLine();
            throw new BusinessException(
                    BizError.INVALID_TRAIN_PLACE,
                    msg,
                    Map.of(
                            "options", Place.optionProps(),
                            "input", szPlace
                    )
            	);
        }
        
        Instant now = Instant.now();
        // 冷卻判斷
        if (c.getCooldownUntil() != null && now.isBefore(c.getCooldownUntil())) {
            Duration remain = Duration.between(now, c.getCooldownUntil());
            if (remain.isNegative()) remain = Duration.ZERO;

            String msg = "⏳ 你尚在調息中，還需 " + remain.getSeconds() + " 才能再次修練。";
            throw new BusinessException(
            		BizError.COOLDOWN_ACTIVE, 
            		msg, 
            		Map.of("remain", remain.getSeconds())
            	);
        }

        // 須突破或是頂境界
        Realm currentRealm = c.getRealm();
        if (c.getCultivation() >= currentRealm.getXpRequired() || currentRealm.isMax()) {
            throw new BusinessException(BizError.NO_CULTIVATION_REQUIRED);
        }
		
	}

	/**
	 * 計算修為公式並套用，回傳隨機浮動比例
	 */
	private double computeDeltaXp(Cultivator c, Place place) {
        RootType root = Objects.requireNonNull(c.getRootType());
        Physique phy = Objects.requireNonNull(c.getPhysique());
        Realm realm = Objects.requireNonNull(c.getRealm());

        // 1) 主量：根基 × 純度（乘法）
        double basePower = root.getBasePower();
        double purityFactor = c.getRootPurity() / 1000.0;

        // 2) 次量：把倍率轉成「相對加成」加總後一次套用（避免乘法交叉項）
        //    例如 qiRateBonus=1.14 → 相對加成=+0.14
        double bonusLinear =
                (realm.getQiRateBonus() - 1.0) +
                (phy.getQiRate()        - 1.0) +
                (place.getMultiplier()  - 1.0) +
                (systemXpMultiplier     - 1.0);

        // 3) 合成（不含隨機）
        double val = basePower * purityFactor * (bonusLinear + 1.0);

        // 4) 隨機在最後套用：±30%（即 0.7 ~ 1.3）
        double rnd = 1.0 + uniform(-0.30, 0.30);
        val *= rnd;

        long delta = Math.max(1L, Math.round(val));             // 至少 1 點
        
    	c.setCultivation(c.getCultivation() + delta);
        applyXpAndMaybePromote(c);
        
        return rnd;
    }
    
    private void applyXpAndMaybePromote(Cultivator c) {
		while (c.getCultivation() >= c.getRealm().getXpRequired()) {
			
			Realm realm = c.getRealm();
			
			if (realm.isBreakthroughGate() || realm.isMax()) {
				c.setCultivation(realm.getXpRequired());
				break;

			} else {
				Realm next = realm.next();
				c.setRealm(next);
			}

		}
    }

    private static double uniform(double min, double max) {
        return min + (max - min) * RNG.nextDouble();
    }

}
