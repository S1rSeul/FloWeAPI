package com.floweapp.flowe_api.question.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "couple_daily_questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoupleDailyQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "couple_id", nullable = false)
    private UUID coupleId;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "assigned_date", nullable = false)
    private LocalDate assignedDate;

    @Column(name = "user1_answer", columnDefinition = "TEXT")
    private String user1Answer;

    @Column(name = "user2_answer", columnDefinition = "TEXT")
    private String user2Answer;

    @Column(name = "user1_answered_at")
    private OffsetDateTime user1AnsweredAt;

    @Column(name = "user2_answered_at")
    private OffsetDateTime user2AnsweredAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
    }
}
