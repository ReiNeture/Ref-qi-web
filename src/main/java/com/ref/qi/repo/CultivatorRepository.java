package com.ref.qi.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ref.qi.domain.Cultivator;

public interface CultivatorRepository extends JpaRepository<Cultivator, Long> {
	
    Optional<Cultivator> findByPlayerId(Long playerId);
    
    @EntityGraph(attributePaths = "player")
    Optional<Cultivator> findByPlayerDcId(String dcId);
    
    @Modifying
    @Query("delete from Cultivator c where c.player.id = :playerId")
    int deleteByPlayerId(@Param("playerId") Long playerId);
    
    @EntityGraph(attributePaths = "player")
    List<Cultivator> findTop10ByOrderByCultivationDesc();
    
}