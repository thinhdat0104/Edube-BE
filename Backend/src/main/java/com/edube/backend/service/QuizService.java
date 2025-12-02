package com.edube.backend.service;

import com.edube.backend.dto.QuestionDto;
import com.edube.backend.dto.QuizDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.SupportedFileTypes;
import com.edube.backend.mapper.QuizMapper;
import com.edube.backend.model.Lesson;
import com.edube.backend.model.Mentor;
import com.edube.backend.model.Question;
import com.edube.backend.model.Quiz;
import com.edube.backend.repository.LessonRepository;
import com.edube.backend.repository.MentorRepository;
import com.edube.backend.repository.QuizRepository;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private DocxQuestionParserService docxParserService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private MentorRepository mentorRepository;

    /**
     * Create quiz from DOCX file upload
     * @param quizDto Quiz basic information
     * @param docxFile DOCX file containing questions
     * @return Response with created quiz information
     */
    public Response createQuizFromDocx(QuizDto quizDto, MultipartFile docxFile) {
        Response response = new Response();
        
        try {
            // Validate file type
            String extension = FilenameUtils.getExtension(docxFile.getOriginalFilename());
            if (!SupportedFileTypes.DOCUMENT.getFileTypes().contains(extension)) {
                throw new IllegalArgumentException("Unsupported file type: " + extension + ". Only DOCX files are allowed.");
            }

            // Validate quiz data
            if (quizDto.getLesson() == null || quizDto.getLesson().getId() == null) {
                throw new IllegalArgumentException("Lesson ID is required");
            }
            if (quizDto.getMentor() == null || quizDto.getMentor().getId() == null) {
                throw new IllegalArgumentException("Mentor ID is required");
            }
            if (quizDto.getTitle() == null || quizDto.getTitle().trim().isEmpty()) {
                throw new IllegalArgumentException("Quiz title is required");
            }

            // Verify lesson exists
            Optional<Lesson> lesson = lessonRepository.findById(quizDto.getLesson().getId());
            if (lesson.isEmpty()) {
                throw new IllegalArgumentException("Lesson not found with ID: " + quizDto.getLesson().getId());
            }

            // Verify mentor exists
            Optional<Mentor> mentor = mentorRepository.findById(quizDto.getMentor().getId());
            if (mentor.isEmpty()) {
                throw new IllegalArgumentException("Mentor not found with ID: " + quizDto.getMentor().getId());
            }

            // Parse DOCX file
            List<QuestionDto> parsedQuestions = docxParserService.parseDocxFile(docxFile);
            
            // Validate parsed questions
            if (!docxParserService.validateQuestions(parsedQuestions)) {
                throw new IllegalArgumentException("Invalid question format in DOCX file. Please check the format and try again.");
            }

            // Create quiz
            Quiz quiz = new Quiz();
            quiz.setTitle(quizDto.getTitle());
            quiz.setDescription(quizDto.getDescription());
            quiz.setLesson(lesson.get());
            quiz.setMentor(mentor.get());
            quiz.setTimeLimitMinutes(quizDto.getTimeLimitMinutes());
            quiz.setTotalQuestions(parsedQuestions.size());

            Quiz savedQuiz = quizRepository.save(quiz);

            // Create questions
            List<Question> createdQuestions = questionService.createQuestions(parsedQuestions, savedQuiz.getId());

            // Update quiz with question count
            savedQuiz.setTotalQuestions(createdQuestions.size());
            quizRepository.save(savedQuiz);

            response.setStatusCode(201);
            response.setMessage("Quiz created successfully with " + createdQuestions.size() + " questions");
            response.setQuiz(QuizMapper.toQuizDto(savedQuiz));
        } catch (IOException e) {
            response.setStatusCode(500);
            response.setMessage("Error reading DOCX file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            response.setStatusCode(400);
            response.setMessage("Error creating quiz, please contact support");
            System.out.println(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Unexpected error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Create a basic quiz without questions
     * @param quizDto Quiz data
     * @return Response with created quiz
     */
    public Response createQuiz(QuizDto quizDto) {
        Response response = new Response();
        
        try {
            // Validate required fields
            if (quizDto.getLesson() == null || quizDto.getLesson().getId() == null) {
                throw new IllegalArgumentException("Lesson ID is required");
            }
            if (quizDto.getMentor() == null || quizDto.getMentor().getId() == null) {
                throw new IllegalArgumentException("Mentor ID is required");
            }
            if (quizDto.getTitle() == null || quizDto.getTitle().trim().isEmpty()) {
                throw new IllegalArgumentException("Quiz title is required");
            }

            // Verify lesson exists
            Optional<Lesson> lesson = lessonRepository.findById(quizDto.getLesson().getId());
            if (lesson.isEmpty()) {
                throw new IllegalArgumentException("Lesson not found with ID: " + quizDto.getLesson().getId());
            }

            // Verify mentor exists
            Optional<Mentor> mentor = mentorRepository.findById(quizDto.getMentor().getId());
            if (mentor.isEmpty()) {
                throw new IllegalArgumentException("Mentor not found with ID: " + quizDto.getMentor().getId());
            }

            // Create quiz
            Quiz quiz = new Quiz();
            quiz.setTitle(quizDto.getTitle());
            quiz.setDescription(quizDto.getDescription());
            quiz.setLesson(lesson.get());
            quiz.setMentor(mentor.get());
            quiz.setIsAiGenerated(quizDto.getIsAiGenerated());
            quiz.setTimeLimitMinutes(quizDto.getTimeLimitMinutes());
            quiz.setTotalQuestions(0);

            Quiz savedQuiz = quizRepository.save(quiz);

            response.setStatusCode(200);
            response.setMessage("Quiz created successfully");
            response.setQuiz(QuizMapper.toQuizDto(savedQuiz));

        } catch (IllegalArgumentException e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Unexpected error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get quiz by ID
     * @param quizId Quiz ID
     * @return Response with quiz data
     */
    public Response getQuizById(Integer quizId) {
        Response response = new Response();
        
        try {
            Optional<Quiz> quiz = quizRepository.findById(quizId);
            if (quiz.isPresent()) {
                response.setStatusCode(200);
                response.setMessage("Quiz retrieved successfully");
                response.setQuiz(QuizMapper.toQuizDto(quiz.get()));
            } else {
                response.setStatusCode(404);
                response.setMessage("Quiz not found with ID: " + quizId);
            }
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error retrieving quiz: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get all questions for a quiz
     * @param quizId Quiz ID
     * @return Response with questions list
     */
    public Response getQuizQuestions(Integer quizId) {
        Response response = new Response();
        
        try {
            List<Question> questions = questionService.getQuestionsByQuizId(quizId);
            response.setStatusCode(200);
            response.setMessage("Questions retrieved successfully");
            response.setData(questions);
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error retrieving questions: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete quiz and all associated questions
     * @param quizId Quiz ID to delete
     * @return Response with deletion status
     */
    public Response deleteQuiz(Integer quizId) {
        Response response = new Response();
        try {
            Optional<Quiz> quiz = quizRepository.findById(quizId);
            if (quiz.isPresent()) {
                quizRepository.deleteById(quizId);
                response.setStatusCode(200);
                response.setMessage("Quiz deleted successfully");
            } else {
                response.setStatusCode(404);
                response.setMessage("Quiz not found with ID: " + quizId);
            }
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error deleting quiz: " + e.getMessage());
        }

        return response;
    }
}
