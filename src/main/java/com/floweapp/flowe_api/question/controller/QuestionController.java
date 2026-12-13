package com.floweapp.flowe_api.question.controller;

import com.floweapp.flowe_api.common.dto.PageResponseDto;
import com.floweapp.flowe_api.question.dto.AnswerQuestionRequestDto;
import com.floweapp.flowe_api.question.dto.DailyQuestionResponseDto;
import com.floweapp.flowe_api.question.service.QuestionService;
import com.floweapp.flowe_api.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/today")
    public ResponseEntity<DailyQuestionResponseDto> getTodayQuestion(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(questionService.getTodayQuestion(currentUser));
    }

    @PostMapping("/today/answer")
    public ResponseEntity<DailyQuestionResponseDto> answerTodayQuestion(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody AnswerQuestionRequestDto request
    ) {
        return ResponseEntity.ok(questionService.answerTodayQuestion(currentUser, request));
    }

    @GetMapping("/history")
    public ResponseEntity<PageResponseDto<DailyQuestionResponseDto>> getHistory(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(questionService.getHistory(currentUser, page, size));
    }
}
