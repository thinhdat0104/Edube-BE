package com.edube.backend.controller;

import com.edube.backend.dto.QuizDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    @Autowired
    private QuizService quizService;

    /**
     * Create quiz from DOCX file upload
     * @param quizDto Quiz basic information (title, description, lesson, mentor, etc.)
     * @param docxFile DOCX file containing questions in the specified format
     * @return Response with created quiz information
     */
    @PostMapping("/create-from-docx")
    public ResponseEntity<Response> createQuizFromDocx(
            @ModelAttribute QuizDto quizDto,
            @RequestPart("docxFile") MultipartFile docxFile) {
        
        Response response = quizService.createQuizFromDocx(quizDto, docxFile);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Create a basic quiz without questions
     * @param quizDto Quiz data
     * @return Response with created quiz
     */
    @PostMapping
    public ResponseEntity<Response> createQuiz(@RequestBody QuizDto quizDto) {
        Response response = quizService.createQuiz(quizDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get quiz by ID
     * @param quizId Quiz ID
     * @return Response with quiz data
     */
    @GetMapping("/{quizId}")
    public ResponseEntity<Response> getQuizById(@PathVariable Integer quizId) {
        Response response = quizService.getQuizById(quizId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get all questions for a quiz
     * @param quizId Quiz ID
     * @return Response with questions list
     */
    @GetMapping("/{quizId}/questions")
    public ResponseEntity<Response> getQuizQuestions(@PathVariable Integer quizId) {
        Response response = quizService.getQuizQuestions(quizId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Delete quiz and all associated questions
     * @param quizId Quiz ID to delete
     * @return Response with deletion status
     */
    @DeleteMapping("/{quizId}")
    public ResponseEntity<Response> deleteQuiz(@PathVariable Integer quizId) {
        Response response = quizService.deleteQuiz(quizId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
