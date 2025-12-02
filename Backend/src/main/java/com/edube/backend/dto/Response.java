package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {
    private int statusCode;
    private Integer id;
    private String message;
    private String token;
    private String expirationTime;
    private String role;
    private String username;
    private String password;
    private UserDto user;
    private CourseDto course;
    private List<CourseDto> courses;
    private SectionDto section;
    private List<SectionDto> sections;
    private ChatConversationDto chatConversation;
    private LessonDto lesson;
    private List<LessonDto> lessons;
    private List<ChatConversationDto> chatConversations;
    private ChatMessageDto chatMessage;
    private List<ChatMessageDto> chatMessages;
    private MentorDto mentor;
    private List<MentorDto> mentors;
    private QuizDto quiz;
    private List<QuizDto> quizzes;
    private QuestionDto question;
    private List<QuestionDto> questions;
    private Object data; // Generic data field for any object
    private Integer totalActiveCourses;
    // Trường này sẽ chứa tổng số học viên duy nhất
    private Integer totalLearners;

    // --- THÊM TRƯỜNG MỚI ---
    private List<LearnerDto> learners;
    // --- KẾT THÚC ---
}
