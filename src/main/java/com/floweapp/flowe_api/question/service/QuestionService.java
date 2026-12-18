package com.floweapp.flowe_api.question.service;

import com.floweapp.flowe_api.common.dto.PageResponseDto;
import com.floweapp.flowe_api.couple.entity.Couple;
import com.floweapp.flowe_api.couple.exception.CoupleNotActiveException;
import com.floweapp.flowe_api.couple.exception.CoupleNotFoundException;
import com.floweapp.flowe_api.couple.repository.CoupleRepository;
import com.floweapp.flowe_api.question.dto.AnswerQuestionRequestDto;
import com.floweapp.flowe_api.question.dto.DailyQuestionResponseDto;
import com.floweapp.flowe_api.question.entity.CoupleDailyQuestion;
import com.floweapp.flowe_api.question.entity.Question;
import com.floweapp.flowe_api.question.repository.CoupleDailyQuestionRepository;
import com.floweapp.flowe_api.question.repository.QuestionRepository;
import com.floweapp.flowe_api.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CoupleDailyQuestionRepository dailyQuestionRepository;
    private final CoupleRepository coupleRepository;

    // метод НЕ @Transactional, чтобы мы могли поймать ошибку БД и сделать новый запрос
    public DailyQuestionResponseDto getTodayQuestion(User currentUser) {
        Couple couple = getActiveCoupleOrThrow(currentUser.getId());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        CoupleDailyQuestion dailyQuestion = dailyQuestionRepository
                .findByCoupleIdAndAssignedDate(couple.getId(), today)
                .orElse(null);

        if (dailyQuestion == null) {
            try {
                dailyQuestion = createTodayQuestion(couple.getId(), today);
            } catch (DataIntegrityViolationException e) {
                log.info("Предотвращено состояние гонки: вопрос для пары {} уже создан", couple.getId());
                dailyQuestion = dailyQuestionRepository
                        .findByCoupleIdAndAssignedDate(couple.getId(), today)
                        .orElseThrow(() -> new IllegalStateException("Ошибка получения существующего вопроса"));
            }
        }

        Question question = questionRepository.findById(dailyQuestion.getQuestionId())
                .orElseThrow(() -> new IllegalStateException("Вопрос не найден"));

        return mapToDto(dailyQuestion, question, couple, currentUser.getId());
    }

    @Transactional
    protected CoupleDailyQuestion createTodayQuestion(UUID coupleId, LocalDate today) {
        Question randomQuestion = questionRepository.findRandomUnusedQuestion(coupleId)
                .orElseGet(() -> questionRepository.findRandomQuestion()
                        .orElseThrow(() -> new IllegalStateException("В БД нет доступных вопросов")));

        CoupleDailyQuestion newDailyQuestion = CoupleDailyQuestion.builder()
                .coupleId(coupleId)
                .questionId(randomQuestion.getId())
                .assignedDate(today)
                .build();

        return dailyQuestionRepository.saveAndFlush(newDailyQuestion);
    }

    @Transactional
    public DailyQuestionResponseDto answerTodayQuestion(User currentUser, AnswerQuestionRequestDto request) {
        Couple couple = getActiveCoupleOrThrow(currentUser.getId());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        CoupleDailyQuestion dq = dailyQuestionRepository
                .findByCoupleIdAndAssignedDate(couple.getId(), today)
                .orElseThrow(() -> new IllegalStateException("Нет вопроса на сегодня"));

        boolean isUser1 = couple.getUser1Id().equals(currentUser.getId());

        if (isUser1 && dq.getUser1Answer() != null) {
            throw new IllegalArgumentException("Вы уже ответили на сегодняшний вопрос");
        }
        if (!isUser1 && dq.getUser2Answer() != null) {
            throw new IllegalArgumentException("Вы уже ответили на сегодняшний вопрос");
        }

        String answerText = request.answer().trim();
        OffsetDateTime now = OffsetDateTime.now();

        if (isUser1) {
            dq.setUser1Answer(answerText);
            dq.setUser1AnsweredAt(now);
        } else {
            dq.setUser2Answer(answerText);
            dq.setUser2AnsweredAt(now);
        }

        dailyQuestionRepository.save(dq);

        Question question = questionRepository.findById(dq.getQuestionId())
                .orElseThrow(() -> new IllegalStateException("Вопрос не найден"));

        return mapToDto(dq, question, couple, currentUser.getId());
    }

    @Transactional(readOnly = true)
    public PageResponseDto<DailyQuestionResponseDto> getHistory(User currentUser, int page, int size) {
        Couple couple = getActiveCoupleOrThrow(currentUser.getId());

        int pageSize = Math.min(size, 50);
        Pageable pageable = PageRequest.of(page, pageSize);

        Page<CoupleDailyQuestion> historyPage = dailyQuestionRepository
                .findByCoupleIdAndUser1AnswerIsNotNullAndUser2AnswerIsNotNullOrderByAssignedDateDesc(
                        couple.getId(), pageable
                );

        List<UUID> questionIds = historyPage.getContent().stream()
                .map(CoupleDailyQuestion::getQuestionId)
                .toList();

        Map<UUID, Question> questionsMap = questionRepository.findAllById(questionIds).stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));

        List<DailyQuestionResponseDto> items = historyPage.getContent().stream()
                .map(dq -> {
                    Question q = questionsMap.get(dq.getQuestionId());
                    return mapToDto(dq, q, couple, currentUser.getId());
                })
                .toList();

        return new PageResponseDto<>(
                items,
                historyPage.getNumber(),
                historyPage.getSize(),
                historyPage.getTotalElements(),
                historyPage.getTotalPages(),
                historyPage.hasNext()
        );
    }

    private DailyQuestionResponseDto mapToDto(CoupleDailyQuestion dq, Question q, Couple couple, UUID currentUserId) {
        boolean isUser1 = couple.getUser1Id().equals(currentUserId);

        String myAnswer = isUser1 ? dq.getUser1Answer() : dq.getUser2Answer();
        String partnerAnswerRaw = isUser1 ? dq.getUser2Answer() : dq.getUser1Answer();
        boolean isPartnerAnswered = partnerAnswerRaw != null;

        String partnerAnswer = (myAnswer != null && isPartnerAnswered) ? partnerAnswerRaw : null;

        return new DailyQuestionResponseDto(
                dq.getId(),
                q.getId(),
                q.getText(),
                q.getCategory(),
                dq.getAssignedDate(),
                myAnswer,
                isPartnerAnswered,
                partnerAnswer
        );
    }

    private Couple getActiveCoupleOrThrow(UUID userId) {
        Couple couple = coupleRepository.findByUserId(userId)
                .orElseThrow(CoupleNotFoundException::new);
        if (!couple.isActive()) {
            throw new CoupleNotActiveException();
        }
        return couple;
    }
}
