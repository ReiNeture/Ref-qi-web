package com.ref.qi.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.domain.Cultivator;
import com.ref.qi.domain.Player;
import com.ref.qi.dto.CultivatorDTO;
import com.ref.qi.exception.BizError;
import com.ref.qi.exception.BusinessException;
import com.ref.qi.game.cultivation.model.Physique;
import com.ref.qi.game.cultivation.model.Realm;
import com.ref.qi.game.cultivation.model.RootType;
import com.ref.qi.repo.CultivatorRepository;
import com.ref.qi.repo.PlayerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IdentifyService {
	
	private final PlayerRepository playerRepo;
	
	private final CultivatorRepository cultRepo;
	
	private static final SecureRandom RNG = new SecureRandom();
	
	/**
     * 鑑定靈根（若無資料會建立 Player 與 Cultivator）
     */
    @Transactional
    public CultivatorDTO identify() {
    	String dcId = AuthUtils.dcId();
    	
        Player player = playerRepo.findByDcId(dcId).orElseGet(() -> {
            Player p = new Player();
            p.setDcId(dcId);
            return playerRepo.save(p);
        });

        Optional<Cultivator> existing = cultRepo.findByPlayerId(player.getId());
        if (existing.isPresent()) {
        	throw new BusinessException(BizError.ALREADY_IDENTIFIED);
        }

        // 2) 抽靈根
        RootType root = rollRootType();

        // 3) 靈根純度（千分比，最低 50% = 500）
        int purity = rollPurityThousandth(500, 1000);

        // 4) 抽體質
        Physique physique = rollPhysique();

        // 5) 角色預設值
        Cultivator c = new Cultivator();
        c.setPlayer(player);
        c.setRootType(root);
        c.setRootPurity(purity);
        c.setPhysique(physique);
        c.setRealm(Realm.QI_1);  // 練氣一層
        c.setCultivation(0L);
        c.setLastTickAt(Instant.now());

        cultRepo.save(c);
        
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
     * 靈根抽取規則：
     * - 大多數：偽/真靈根（例如 65% 偽、25% 真）
     * - 稀有：變異靈根（暗、風、冰）共 7%
     * - 罕見：天靈根（五行：金木水火土）共 3%
     * 依需求可自行微調百分比。
     */
    private RootType rollRootType() {
        int roll = RNG.nextInt(10000); // 0..9999 → 支援到 0.01%
        // 0 - 6499 : 偽靈根 65%
        if (roll < 6500) return RootType.FAKE;
        // 6500 - 8999 : 真靈根 25%
        if (roll < 9000) return RootType.REAL;
        // 9000 - 9699 : 變異（暗、風、冰）7%
        if (roll < 9700) {
            RootType[] mutated = {RootType.DARK, RootType.WIND, RootType.ICE};
            return mutated[RNG.nextInt(mutated.length)];
        }
        // 9700 - 9999 : 天靈根（金、木、水、火、土）3%
        if (roll < 9999) {
        	RootType[] heavenly = {RootType.GOLD, RootType.WOOD, RootType.WATER, RootType.FIRE, RootType.EARTH};
        	return heavenly[RNG.nextInt(heavenly.length)];
        }
        
        return RootType.DARKS;
    }

    /**
     * 靈根純度（千分比），含上下限（例：500~1000）
     */
    private int rollPurityThousandth(int minInclusive, int maxInclusive) {
        if (minInclusive < 0) minInclusive = 0;
        if (maxInclusive > 1000) maxInclusive = 1000;
        if (minInclusive > maxInclusive) minInclusive = maxInclusive;
        return minInclusive + RNG.nextInt(maxInclusive - minInclusive + 1);
    }

    /**
     * 體質抽取：
     * - 95% 凡體
     * - 5% 先天體質（依稀有度做加權：稀有>罕見>傳說）
     */
    private Physique rollPhysique() {
        int roll = RNG.nextInt(100); // 0..99
        if (roll < 95) {
            return Physique.MORTAL_BODY;
        }
        // 先天清單（category = "先天"）
        List<Physique> innate = List.of(
                Physique.YUAN_YANG_BODY,
                Physique.THREE_SUN_BODY,
                Physique.INNATE_CHARM_BODY,
                Physique.DRAGON_ROAR_BODY,
                Physique.JADE_PHOENIX_MARROW,
                Physique.INNATE_DAO_BODY
        );
        // 依 rarity 給權重：2→5, 3→2, 4→1（越稀有越難抽）
        Map<Physique, Integer> weights = new EnumMap<>(Physique.class);
        for (Physique p : innate) {
            int w = switch (p.getRarity()) {
                case 2 -> 5;
                case 3 -> 2;
                case 4 -> 1;
                default -> 1;
            };
            weights.put(p, w);
        }
        int total = weights.values().stream().mapToInt(Integer::intValue).sum();
        int r = RNG.nextInt(total);
        int acc = 0;
        for (Physique p : innate) {
            acc += weights.get(p);
            if (r < acc) return p;
        }
        return Physique.MORTAL_BODY; // 理論不會到這
    }
    
}
