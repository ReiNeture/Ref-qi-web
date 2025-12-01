package com.ref.qi.domain;

import java.time.Instant;

import com.ref.qi.game.secretrealm.model.SecretRealmCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "realm_exploration",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_realm_exploration_cultivator_realm",
                columnNames = {"cultivator_id", "realm_code"}
        )
)
public class RealmExploration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cultivator_id", nullable = false)
    private Cultivator cultivator;

    @Enumerated(EnumType.STRING)
    @Column(name = "realm_code", nullable = false, length = 64)
    private SecretRealmCode realmCode;

    /**
     * 探索完成度（0 ~ 100）
     */
    @Column(name = "progress", nullable = false)
    private int progress = 0;

    /**
     * 探索次數紀錄（純統計，未來可用）
     */
    @Column(name = "attempts", nullable = false)
    private int attempts = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private long version;

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public void increaseAttempts() {
        this.attempts++;
    }

    public void increaseProgress(int delta) {
        if (delta <= 0) {
            return;
        }
        this.progress = Math.min(100, this.progress + delta);
    }
    
}