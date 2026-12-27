package com.jjuny.coupleroom.couple;

import com.jjuny.coupleroom.member.Member;
import com.jjuny.coupleroom.member.MemberRepository;
import com.jjuny.coupleroom.member.Provider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CoupleMemberRepositoryTest {

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    CoupleRepository coupleRepository;

    @Autowired
    CoupleMemberRepository coupleMemberRepository;

    @Test
    @DisplayName("커플 구성원을 저장하면 활성 상태로 저장된다")
    void saveCoupleMember() {
        Member junyoung = memberRepository.save(new Member(Provider.KAKAO, "1001", "준영"));
        Couple couple = coupleRepository.save(new Couple(LocalDate.of(2026, 1, 1)));

        CoupleMember saved = coupleMemberRepository.saveAndFlush(
                new CoupleMember(couple, junyoung, CoupleRole.INVITER));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isActive()).isTrue();
        assertThat(saved.getRole()).isEqualTo(CoupleRole.INVITER);
    }

    @Test
    @DisplayName("한 회원은 두 커플에 동시에 활성 상태로 속할 수 없다")
    void cannotJoinTwoActiveCouples() {
        Member junyoung = memberRepository.save(new Member(Provider.KAKAO, "1001", "준영"));
        Couple first = coupleRepository.save(new Couple(LocalDate.of(2026, 1, 1)));
        Couple second = coupleRepository.save(new Couple(LocalDate.of(2026, 6, 1)));
        coupleMemberRepository.saveAndFlush(new CoupleMember(first, junyoung, CoupleRole.INVITER));

        assertThatThrownBy(() -> coupleMemberRepository.saveAndFlush(
                new CoupleMember(second, junyoung, CoupleRole.INVITER)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("기존 커플을 해제하면 새 커플에 연결할 수 있다")
    void canJoinNewCoupleAfterDeactivate() {
        Member junyoung = memberRepository.save(new Member(Provider.KAKAO, "1001", "준영"));
        Couple first = coupleRepository.save(new Couple(LocalDate.of(2026, 1, 1)));
        Couple second = coupleRepository.save(new Couple(LocalDate.of(2026, 6, 1)));
        CoupleMember old = coupleMemberRepository.saveAndFlush(
                new CoupleMember(first, junyoung, CoupleRole.INVITER));

        old.deactivate();
        coupleMemberRepository.flush();

        CoupleMember renewed = coupleMemberRepository.saveAndFlush(
                new CoupleMember(second, junyoung, CoupleRole.INVITER));

        assertThat(renewed.isActive()).isTrue();
    }
}