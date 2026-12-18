package com.floweapp.flowe_api.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnswerQuestionRequestDto(
        @NotBlank(message = "Ответ не может быть пустым")
        @Size(max = 1000, message = "Размер ответа не должен превышать 1000 символов")
        String answer
) {}
