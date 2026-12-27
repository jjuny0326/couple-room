package com.jjuny.coupleroom.room;

import com.jjuny.coupleroom.couple.Couple;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room {

    private static final long BASE_EXPANSION_COST = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "couple_id")
    private Couple couple;

    @Column(nullable = false)
    private int level;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Room(Couple couple) {
        this.couple = couple;
        this.level = 1;
    }

    public int petCapacity() {
        return level;
    }

    public long expansionCost() {
        return BASE_EXPANSION_COST * (long) Math.pow(2, level - 1);
    }

    public void expand() {
        this.level++;
    }
}