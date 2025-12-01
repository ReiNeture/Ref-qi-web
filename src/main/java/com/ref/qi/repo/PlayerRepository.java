package com.ref.qi.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ref.qi.domain.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<Player> findByDcId(String dcId);
}