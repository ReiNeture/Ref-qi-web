package com.ref.qi.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ref.qi.domain.RealmExploration;
import com.ref.qi.game.secretrealm.model.SecretRealmCode;

public interface RealmExplorationRepository extends JpaRepository<RealmExploration, Long> {

    Optional<RealmExploration> findByCultivatorIdAndRealmCode(Long cultivatorId, SecretRealmCode realmCode);

    List<RealmExploration> findByCultivatorId(Long cultivatorId);
}