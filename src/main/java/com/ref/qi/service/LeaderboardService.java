package com.ref.qi.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ref.qi.dto.LeaderboardEntryDTO;
import com.ref.qi.repo.CultivatorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final CultivatorRepository cultivatorRepository;

    @Transactional(readOnly = true)
    public List<LeaderboardEntryDTO> getTop10ByCultivation() {
        AtomicInteger rank = new AtomicInteger(0);

        return cultivatorRepository.findTop10ByOrderByCultivationDesc()
                .stream()
                .map(c -> new LeaderboardEntryDTO(
                        rank.incrementAndGet(),
                        c.getPlayer().getDcId(),
                        c.getPhysique().getDisplayName(),
                        c.getRootType().getDisplayName(),
                        c.getRealm().getDisplayName(),
                        c.getCultivation()
                ))
                .toList();
    }
    
}