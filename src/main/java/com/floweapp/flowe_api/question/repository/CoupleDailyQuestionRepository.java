package com.floweapp.flowe_api.question.repository;

import com.floweapp.flowe_api.question.entity.CoupleDailyQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface CoupleDailyQuestionRepository extends JpaRepository<CoupleDailyQuestion, UUID> {
    Optional<CoupleDailyQuestion> findByCoupleIdAndAssignedDate(UUID coupleId, LocalDate assignedDate);

    Page<CoupleDailyQuestion> findByCoupleIdAndUser1AnswerIsNotNullAndUser2AnswerIsNotNullOrderByAssignedDateDesc(
            UUID coupleId,
            Pageable pageable
    );
}


