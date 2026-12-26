package com.jjuny.coupleroom.couple;

import com.jjuny.coupleroom.member.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CoupleMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "couple_id")
    private Couple couple;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CoupleRole role;

    @Column(nullable = false)
    private boolean active;

    public CoupleMember(Couple couple, Member member, CoupleRole role) {
        this.couple = couple;
        this.member = member;
        this.role = role;
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}