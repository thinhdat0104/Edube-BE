package com.edube.backend.service;

import com.edube.backend.dto.QuestionDto;
import com.edube.backend.enums.QuestionTypes;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DocxQuestionParserService {

    // Regex patterns for parsing DOCX content
    private static final Pattern QUESTION_PATTERN = Pattern.compile("^Q(\\d+)\\.\\s*(.+)$");
    private static final Pattern OPTION_PATTERN = Pattern.compile("^([A-D])\\.\\s*(.+)$");
    private static final Pattern ANSWER_PATTERN = Pattern.compile("ans:\\s*([A-D,\\s]+)");
    private static final Pattern POINTS_PATTERN = Pattern.compile("pts:\\s*(\\d+)");

    /**
     * Parse DOCX file and extract questions
     * @param file DOCX file containing questions
     * @return List of parsed questions
     * @throws IOException if file cannot be read
     */
    public List<QuestionDto> parseDocxFile(MultipartFile file) throws IOException {
        List<QuestionDto> questions = new ArrayList<>();
        
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            QuestionDto currentQuestion = null;
            List<String> currentOptions = new ArrayList<>();
            String currentAnswer = null;
            Integer currentPoints = 1;
            int orderIndex = 1;

            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText().trim();
                
                if (text.isEmpty()) {
                    continue;
                }

                // Check if this is a question
                Matcher questionMatcher = QUESTION_PATTERN.matcher(text);
                if (questionMatcher.matches()) {
                    // Save previous question if exists
                    if (currentQuestion != null) {
                        currentQuestion.setOptions(String.join("|", currentOptions));
                        currentQuestion.setCorrectAnswers(currentAnswer);
                        currentQuestion.setPoints(currentPoints);
                        currentQuestion.setOrderIndex(orderIndex++);
                        questions.add(currentQuestion);
                    }

                    // Start new question
                    currentQuestion = new QuestionDto();
                    currentQuestion.setQuestionText(questionMatcher.group(2));
                    currentQuestion.setQuestionType(QuestionTypes.single_choice); // Default to single choice
                    currentOptions = new ArrayList<>();
                    currentAnswer = null;
                    currentPoints = 1;
                }
                // Check if this is an option
                else if (text.matches("^([A-D])\\.\\s*(.+)$")) {
                    Matcher optionMatcher = OPTION_PATTERN.matcher(text);
                    if (optionMatcher.matches()) {
                        currentOptions.add(optionMatcher.group(2));
                    }
                }
                // Check if this is an answer specification
                else if (text.startsWith("ans:")) {
                    Matcher answerMatcher = ANSWER_PATTERN.matcher(text);
                    if (answerMatcher.matches()) {
                        currentAnswer = answerMatcher.group(1).trim();
                        // Determine question type based on answer format
                        if (currentAnswer.contains(",")) {
                            currentQuestion.setQuestionType(QuestionTypes.multiple_choice);
                        } else {
                            currentQuestion.setQuestionType(QuestionTypes.single_choice);
                        }
                    }
                }
                // Check if this is a points specification
                else if (text.toLowerCase().startsWith("pts:")) {
                    Matcher pointsMatcher = POINTS_PATTERN.matcher(text.toLowerCase());
                    if (pointsMatcher.matches()) {
                        currentPoints = Integer.parseInt(pointsMatcher.group(1));
                    }
                }
            }

            // Save the last question
            if (currentQuestion != null) {
                currentQuestion.setOptions(String.join("|", currentOptions));
                currentQuestion.setCorrectAnswers(currentAnswer);
                currentQuestion.setPoints(currentPoints);
                currentQuestion.setOrderIndex(orderIndex);
                questions.add(currentQuestion);
            }
        }

        return questions;
    }

    /**
     * Validate parsed questions for completeness
     * @param questions List of questions to validate
     * @return true if all questions are valid
     */
    public boolean validateQuestions(List<QuestionDto> questions) {
        if (questions == null || questions.isEmpty()) {
            return false;
        }

        for (QuestionDto question : questions) {
            if (question.getQuestionText() == null || question.getQuestionText().trim().isEmpty()) {
                return false;
            }
            if (question.getOptions() == null || question.getOptions().trim().isEmpty()) {
                return false;
            }
            if (question.getCorrectAnswers() == null || question.getCorrectAnswers().trim().isEmpty()) {
                return false;
            }
            if (question.getPoints() == null || question.getPoints() <= 0) {
                return false;
            }
        }

        return true;
    }
}
