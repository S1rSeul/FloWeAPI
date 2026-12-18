package com.floweapp.flowe_api.question.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DailyQuestionResponseDto(
        UUID id,
        UUID questionId,
        String text,
        String category,
        OffsetDateTime assignedDate,

        String myAnswer,
        boolean isPartnerAnswered,
        String partnerAnswer
) {}
