package com.edube.backend.service;

import com.edube.backend.dto.QuestionDto;
import com.edube.backend.model.Question;
import com.edube.backend.model.Quiz;
import com.edube.backend.repository.QuestionRepository;
import com.edube.backend.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    /**
     * Create a single question
     * @param questionDto Question data transfer object
     * @return Created question entity
     */
    public Question createQuestion(QuestionDto questionDto) {
        Question question = new Question();
        
        // Set basic question properties
        question.setQuestionText(questionDto.getQuestionText());
        question.setQuestionType(questionDto.getQuestionType());
        question.setOptions(questionDto.getOptions());
        question.setCorrectAnswers(questionDto.getCorrectAnswers());
        question.setExplanation(questionDto.getExplanation());
        question.setPoints(questionDto.getPoints());
        question.setIsAiGenerated(questionDto.getIsAiGenerated());
        question.setOrderIndex(questionDto.getOrderIndex());

        // Set quiz relationship
        if (questionDto.getQuizId() != null) {
            Optional<Quiz> quiz = quizRepository.findById(questionDto.getQuizId());
            if (quiz.isPresent()) {
                question.setQuiz(quiz.get());
            } else {
                throw new IllegalArgumentException("Quiz not found with ID: " + questionDto.getQuizId());
            }
        }

        return questionRepository.save(question);
    }

    /**
     * Create multiple questions for a quiz
     * @param questions List of question DTOs
     * @param quizId Quiz ID to associate questions with
     * @return List of created question entities
     */
    public List<Question> createQuestions(List<QuestionDto> questions, Integer quizId) {
        Optional<Quiz> quiz = quizRepository.findById(quizId);
        if (quiz.isEmpty()) {
            throw new IllegalArgumentException("Quiz not found with ID: " + quizId);
        }

        List<Question> createdQuestions = new ArrayList<>();
        
        for (QuestionDto questionDto : questions) {
            Question question = new Question();
            question.setQuestionText(questionDto.getQuestionText());
            question.setQuestionType(questionDto.getQuestionType());
            question.setOptions(questionDto.getOptions());
            question.setCorrectAnswers(questionDto.getCorrectAnswers());
            question.setExplanation(questionDto.getExplanation());
            question.setPoints(questionDto.getPoints());
            question.setIsAiGenerated(questionDto.getIsAiGenerated());
            question.setOrderIndex(questionDto.getOrderIndex());
            question.setQuiz(quiz.get());
            
            createdQuestions.add(questionRepository.save(question));
        }

        return createdQuestions;
    }

    /**
     * Get all questions for a specific quiz
     * @param quizId Quiz ID
     * @return List of questions
     */
    public List<Question> getQuestionsByQuizId(Integer quizId) {
        return questionRepository.findByQuizId(quizId);
    }

    /**
     * Get a question by ID
     * @param questionId Question ID
     * @return Question entity or null if not found
     */
    public Optional<Question> getQuestionById(Integer questionId) {
        return questionRepository.findById(questionId);
    }

    /**
     * Update a question
     * @param questionId Question ID to update
     * @param questionDto Updated question data
     * @return Updated question entity
     */
    public Question updateQuestion(Integer questionId, QuestionDto questionDto) {
        Optional<Question> existingQuestion = questionRepository.findById(questionId);
        if (!existingQuestion.isPresent()) {
            throw new IllegalArgumentException("Question not found with ID: " + questionId);
        }

        Question question = existingQuestion.get();
        question.setQuestionText(questionDto.getQuestionText());
        question.setQuestionType(questionDto.getQuestionType());
        question.setOptions(questionDto.getOptions());
        question.setCorrectAnswers(questionDto.getCorrectAnswers());
        question.setExplanation(questionDto.getExplanation());
        question.setPoints(questionDto.getPoints());
        question.setIsAiGenerated(questionDto.getIsAiGenerated());
        question.setOrderIndex(questionDto.getOrderIndex());

        return questionRepository.save(question);
    }

    /**
     * Delete a question
     * @param questionId Question ID to delete
     */
    public void deleteQuestion(Integer questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new IllegalArgumentException("Question not found with ID: " + questionId);
        }
        questionRepository.deleteById(questionId);
    }
}
