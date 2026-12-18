package com.floweapp.flowe_api.question.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DailyQuestionResponseDto(
        UUID id,
        UUID questionId,
        String text,
        String category,
        LocalDate assignedDate,

        String myAnswer,
        boolean isPartnerAnswered,
        String partnerAnswer
) {}
