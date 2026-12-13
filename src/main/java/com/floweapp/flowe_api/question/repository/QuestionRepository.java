package com.floweapp.flowe_api.question.repository;

import com.floweapp.flowe_api.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface QuestionRepository extends JpaRepository<Question, UUID> {

    @Query(value = """
        SELECT q.* FROM questions q
        WHERE q.id NOT IN (
            SELECT cdq.question_id 
            FROM couple_daily_questions cdq 
            WHERE cdq.couple_id = :coupleId
        )
        ORDER BY RANDOM()
        LIMIT 1
    """, nativeQuery = true)
    Optional<Question> findRandomUnusedQuestion(@Param("coupleId") UUID coupleId);

    @Query(value = "SELECT q.* FROM questions q ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Optional<Question> findRandomQuestion();
}
