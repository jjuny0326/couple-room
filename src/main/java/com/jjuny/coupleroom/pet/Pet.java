package com.jjuny.coupleroom.pet;

import com.jjuny.coupleroom.couple.Couple;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pet {

    private static final int MAX_HUNGER = 100;
    private static final int HUNGER_DECAY_PER_HOUR = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "couple_id")
    private Couple couple;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id")
    private PetSpecies species;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PetStage stage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PetStatus status;

    @Column(length = 20)
    private String name;

    @Column(nullable = false)
    private int exp;

    @Column(nullable = false)
    private int hunger;

    @Column(nullable = false)
    private LocalDateTime hungerUpdatedAt;

    @Column(nullable = false)
    private int affection;

    private LocalDateTime hatchedAt;

    private LocalDateTime graduatedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static Pet newEgg(Couple couple, LocalDateTime now) {
        Pet pet = new Pet();
        pet.couple = couple;
        pet.stage = PetStage.EGG;
        pet.status = PetStatus.ACTIVE;
        pet.exp = 0;
        pet.hunger = MAX_HUNGER;
        pet.hungerUpdatedAt = now;
        pet.affection = 0;
        return pet;
    }

    public int currentHunger(LocalDateTime now) {
        long hours = Duration.between(hungerUpdatedAt, now).toHours();
        long decreased = hunger - hours * HUNGER_DECAY_PER_HOUR;
        return (int) Math.max(0, decreased);
    }

    public void hatch(PetSpecies species, LocalDateTime now) {
        if (this.stage != PetStage.EGG) {
            throw new IllegalStateException("알 상태에서만 부화할 수 있습니다.");
        }
        this.species = species;
        this.stage = PetStage.BABY;
        this.hatchedAt = now;
        this.hunger = MAX_HUNGER;
        this.hungerUpdatedAt = now;
    }

    public void feed(int amount, LocalDateTime now) {
        if (this.stage == PetStage.EGG) {
            throw new IllegalStateException("알은 먹이를 먹을 수 없습니다.");
        }
        this.hunger = Math.min(MAX_HUNGER, currentHunger(now) + amount);
        this.hungerUpdatedAt = now;
    }
}