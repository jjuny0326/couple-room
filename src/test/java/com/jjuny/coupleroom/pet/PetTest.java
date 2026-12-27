package com.jjuny.coupleroom.pet;

import com.jjuny.coupleroom.couple.Couple;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PetTest {

    private final LocalDateTime start = LocalDateTime.of(2026, 12, 27, 9, 0);
    private final PetSpecies rabbit = new PetSpecies("구름토끼", Rarity.COMMON, 60, "토끼");

    private Pet hatchedPet() {
        Pet pet = Pet.newEgg(new Couple(LocalDate.of(2026, 1, 1)), start);
        pet.hatch(rabbit, start);
        return pet;
    }

    @Test
    @DisplayName("배고픔은 1시간마다 5씩 줄어든다")
    void hungerDecreasesOverTime() {
        Pet pet = hatchedPet();

        assertThat(pet.currentHunger(start.plusHours(3))).isEqualTo(85);
    }

    @Test
    @DisplayName("배고픔은 0 아래로 내려가지 않는다")
    void hungerNeverBelowZero() {
        Pet pet = hatchedPet();

        assertThat(pet.currentHunger(start.plusDays(3))).isZero();
    }

    @Test
    @DisplayName("먹이를 주면 지금 배고픔에 더해지고 100을 넘지 않는다")
    void feedAddsToCurrentHunger() {
        Pet pet = hatchedPet();
        LocalDateTime sixHoursLater = start.plusHours(6);

        pet.feed(50, sixHoursLater);

        assertThat(pet.getHunger()).isEqualTo(100);
        assertThat(pet.getHungerUpdatedAt()).isEqualTo(sixHoursLater);
    }

    @Test
    @DisplayName("알은 먹이를 먹을 수 없다")
    void eggCannotEat() {
        Pet egg = Pet.newEgg(new Couple(LocalDate.of(2026, 1, 1)), start);

        assertThatThrownBy(() -> egg.feed(10, start))
                .isInstanceOf(IllegalStateException.class);
    }
}