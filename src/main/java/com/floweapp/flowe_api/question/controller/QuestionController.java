package com.floweapp.flowe_api.question.controller;

import com.floweapp.flowe_api.question.dto.DailyQuestionResponseDto;
import com.floweapp.flowe_api.question.service.QuestionService;
import com.floweapp.flowe_api.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
