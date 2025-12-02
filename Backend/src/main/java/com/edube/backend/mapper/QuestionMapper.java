package com.edube.backend.mapper;

import com.edube.backend.dto.QuestionDto;
import com.edube.backend.model.Question;
import org.springframework.stereotype.Component;

@Component
public class QuestionMapper {

    public static QuestionDto toQuestionDto(Question question) {
        if (question == null) return null;

        return new QuestionDto()
                .setId(question.getId())
                .setQuizId(question.getQuiz() != null ? question.getQuiz().getId() : null)
                .setQuestionText(question.getQuestionText())
                .setQuestionType(question.getQuestionType())
                .setOptions(question.getOptions())
                .setCorrectAnswers(question.getCorrectAnswers())
                .setExplanation(question.getExplanation())
                .setPoints(question.getPoints())
                .setIsAiGenerated(question.getIsAiGenerated())
                .setOrderIndex(question.getOrderIndex());
    }
}
