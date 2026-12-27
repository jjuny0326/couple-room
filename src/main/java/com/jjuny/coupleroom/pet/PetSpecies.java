package com.jjuny.coupleroom.pet;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PetSpecies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rarity rarity;

    @Column(nullable = false)
    private int weight;

    @Column(length = 200)
    private String description;

    public PetSpecies(String name, Rarity rarity, int weight, String description) {
        this.name = name;
        this.rarity = rarity;
        this.weight = weight;
        this.description = description;
    }
}