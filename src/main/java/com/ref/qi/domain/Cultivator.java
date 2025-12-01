package com.ref.qi.domain;

import java.time.Instant;

import com.ref.qi.game.cultivation.model.Physique;
import com.ref.qi.game.cultivation.model.Realm;
import com.ref.qi.game.cultivation.model.RootType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cultivator", uniqueConstraints = @UniqueConstraint(name = "uk_cultivator_player", columnNames = "player_id"))
public class Cultivator {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "player_id", nullable = false)
	private Player player;

	@Enumerated(EnumType.STRING)
	@Column(name = "root_type", nullable = false, length = 32)
	private RootType rootType;

	@Column(name = "root_purity", nullable = false)
	private int rootPurity; // 靈根純度
	
	@Enumerated(EnumType.STRING)
	@Column(name = "physique", nullable = false)
	private Physique physique; // 體質
	
	@Enumerated(EnumType.STRING)
	@Column(name = "realm", nullable = false, length = 32)
	private Realm realm; // 境界

	@Column(name = "cultivation", nullable = false)
	private long cultivation; // 修為

	@Column(name = "cooldown_until")
	private Instant cooldownUntil;

	@Column(name = "last_tick_at")
	private Instant lastTickAt;

	@Version
	private long version;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at")
	private Instant updatedAt;

	@PreUpdate
	void preUpdate() {
		this.updatedAt = Instant.now();
	}

}
