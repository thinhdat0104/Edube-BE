package com.edube.backend.mapper;

import com.edube.backend.dto.LessonDto;
import com.edube.backend.dto.MentorDto;
import com.edube.backend.dto.QuestionDto;
import com.edube.backend.dto.QuizDto;
import com.edube.backend.model.Quiz;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuizMapper {

    public static QuizDto toQuizDto(Quiz quiz) {
        if (quiz == null) return null;

        QuizDto quizDto = new QuizDto();

        if (quiz.getLesson() != null && quiz.getLesson().getId() != null) {
            quizDto.setLesson(new LessonDto().setId(quiz.getLesson().getId()));
        }

        if (quiz.getMentor() != null && quiz.getMentor().getId() != null) {
            quizDto.setMentor(new MentorDto().setId(quiz.getMentor().getId()));
        }

        if (quiz.getQuestions() != null) {
            List<QuestionDto> questions = quiz.getQuestions()
                                                .stream()
                                                .map(QuestionMapper::toQuestionDto)
                                                .toList();
            quizDto.setQuestions(questions);
        }

        return quizDto
                .setId(quiz.getId())
                .setTitle(quiz.getTitle())
                .setDescription(quiz.getDescription())
                .setTotalQuestions(quiz.getTotalQuestions())
                .setTimeLimitMinutes(quiz.getTimeLimitMinutes())
                .setIsAiGenerated(quiz.getIsAiGenerated());
    }
}
