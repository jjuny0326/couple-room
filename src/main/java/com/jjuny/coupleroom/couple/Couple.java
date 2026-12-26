package com.jjuny.coupleroom.couple;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Couple {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate startedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CoupleStatus status;

    private LocalDateTime disconnectedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Couple(LocalDate startedAt) {
        this.startedAt = startedAt;
        this.status = CoupleStatus.ACTIVE;
    }

    public void disconnect() {
        if (this.status != CoupleStatus.ACTIVE) {
            throw new IllegalStateException("연결 중인 커플만 해제할 수 있습니다.");
        }
        this.status = CoupleStatus.DISCONNECTED;
        this.disconnectedAt = LocalDateTime.now();
    }
}