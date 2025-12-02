// [START FULL CODE]
package com.edube.backend.service;

import com.edube.backend.dto.AiChatMessageDto;
import com.edube.backend.dto.ChatMessageDto;
import com.edube.backend.dto.ContentSummaryDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.SummaryTypes;
import com.edube.backend.model.*;
import com.edube.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {
    private final GenerativeAiService generativeAiService;
    private final AiChatSessionRepository aiChatSessionRepository;
    private final AiChatMessageRepository aiChatMessageRepository;
    private final ContentSummaryRepository contentSummaryRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final LearnerRepository learnerRepository;

    /**
     * Process a chat message and generate an AI response.
     */
    @Transactional
    public Response chat(AiChatMessageDto chatMessageDto) {
        Response response = new Response();
        try {
            // 1. Lấy username từ Security Context (Token)
            String username = SecurityContextHolder.getContext().getAuthentication().getName();

            // 2. Tìm Learner dựa trên username
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin học viên cho người dùng: " + username));

            // 3. Tìm hoặc tạo phiên chat (truyền learner vào để kiểm tra/gán)
            AiChatSession session = getOrCreateAiChatSession(chatMessageDto, learner);

            // Build context from course and lesson if available
            String context = buildChatContext(session);

            // Generate AI response using context first
            String aiResponseText = generativeAiService.generateChat(
                    session.getId().toString(),
                    chatMessageDto.getUserMessage(),
                    context
            );

            // Create and save message with both user message and AI response
            AiChatMessage userMessage = new AiChatMessage();
            userMessage.setSession(session);
            userMessage.setUserMessage(chatMessageDto.getUserMessage());
            userMessage.setContextData(context);
            userMessage.setAiResponse(aiResponseText); // Set AI response before saving
            aiChatMessageRepository.save(userMessage);

            // Update session last active time
            session.setLastActive(userMessage.getCreatedAt());
            aiChatSessionRepository.save(session);

            response.setStatusCode(200);
            response.setMessage("Success");
            response.setChatMessage(new ChatMessageDto().setMessage(aiResponseText));

        } catch (Exception e) {
            log.error("Error in chat processing: ", e);
            response.setStatusCode(400);
            response.setMessage("Failed to process chat: " + e.getMessage());
        }
        return response;
    }

    @Transactional
    public Response summarize(ContentSummaryDto summaryDto) {
        Response response = new Response();
        try {
            // 1. Tự động lấy Learner từ Token
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin học viên"));

            // 2. Xử lý nội dung tóm tắt
            String textToSummarize = getTextToSummarize(summaryDto);
            String summaryContent = generativeAiService.summarizeText(textToSummarize);

            // 3. Lưu bản tóm tắt vào Database
            ContentSummary contentSummary = new ContentSummary();
            contentSummary.setLearner(learner);

            if (summaryDto.getCourse() != null && summaryDto.getCourse().getId() != null) {
                Course course = courseRepository.findById(summaryDto.getCourse().getId())
                        .orElseThrow(() -> new RuntimeException("Course not found"));
                contentSummary.setCourse(course);
            }
            if (summaryDto.getLesson() != null && summaryDto.getLesson().getId() != null) {
                Lesson lesson = lessonRepository.findById(summaryDto.getLesson().getId())
                        .orElseThrow(() -> new RuntimeException("Lesson not found"));
                contentSummary.setLesson(lesson);
            }

            contentSummary.setSummaryContent(summaryContent);
            contentSummary.setSummaryType(summaryDto.getSummaryType());
            contentSummary.setIsAiGenerated(true);
            contentSummary.setWordCount(summaryContent.split("\\s+").length);

            contentSummaryRepository.save(contentSummary);

            // 4. Cập nhật DTO để trả về
            summaryDto.setId(contentSummary.getId());
            summaryDto.setSummaryContent(summaryContent);

            response.setStatusCode(200);
            response.setMessage("Summary generated and saved successfully.");

            // --- QUAN TRỌNG: Thêm dòng này để trả về dữ liệu cho Client ---
            response.setData(summaryDto);
            // --------------------------------------------------------------

        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    // Nhận thêm tham số Learner để xác thực quyền sở hữu hoặc gán cho session mới
    private AiChatSession getOrCreateAiChatSession(AiChatMessageDto chatMessageDto, Learner learner) {
        try {
            // Trường hợp 1: Chat tiếp trong session cũ (có ID)
            if (chatMessageDto.getAiChatsession() != null && chatMessageDto.getAiChatsession().getId() != null) {
                AiChatSession existingSession = aiChatSessionRepository.findById(chatMessageDto.getAiChatsession().getId())
                        .orElseThrow(() -> new RuntimeException("AiChatSession not found"));

                // BẢO MẬT: Kiểm tra xem session này có đúng là của learner đang đăng nhập không
                if (!existingSession.getLearner().getId().equals(learner.getId())) {
                    throw new RuntimeException("Bạn không có quyền truy cập vào phiên chat này");
                }
                return existingSession;
            }

            // Trường hợp 2: Tạo session mới
            AiChatSession newSession = new AiChatSession();
            newSession.setLearner(learner); // Sử dụng learner từ token
            newSession.setSessionTitle("New Chat Session");

            // Gắn ngữ cảnh khóa học/bài học nếu có trong request
            if (chatMessageDto.getAiChatsession() != null) {
                if(chatMessageDto.getAiChatsession().getCourse() != null && chatMessageDto.getAiChatsession().getCourse().getId() != null) {
                    Course course = courseRepository.findById(chatMessageDto.getAiChatsession().getCourse().getId()).orElse(null);
                    newSession.setCourse(course);
                }
                if(chatMessageDto.getAiChatsession().getLesson() != null && chatMessageDto.getAiChatsession().getLesson().getId() != null) {
                    Lesson lesson = lessonRepository.findById(chatMessageDto.getAiChatsession().getLesson().getId()).orElse(null);
                    newSession.setLesson(lesson);
                }
            }

            return aiChatSessionRepository.save(newSession);

        } catch (Exception e) {
            log.error("Error creating chat session: ", e);
            throw new RuntimeException("Failed to create chat session: " + e.getMessage());
        }
    }

    private String getTextToSummarize(ContentSummaryDto summaryDto) {
        if (summaryDto.getSummaryType() == SummaryTypes.lesson && summaryDto.getLesson() != null) {
            Lesson lesson = lessonRepository.findById(summaryDto.getLesson().getId())
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));

            // Ưu tiên ContentText, nếu không có thì lấy Description và báo loại bài học
            if (lesson.getContentText() != null && !lesson.getContentText().isBlank()) {
                return lesson.getContentText();
            } else {
                return "Đây là bài học dạng " + lesson.getContentType() + ". " +
                        (lesson.getDescription() != null ? "Mô tả: " + lesson.getDescription() : "Không có nội dung chi tiết.");
            }

        } else if (summaryDto.getSummaryType() == SummaryTypes.course && summaryDto.getCourse() != null) {
            Course course = courseRepository.findById(summaryDto.getCourse().getId())
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            StringBuilder courseContent = new StringBuilder();
            courseContent.append("Khóa học: ").append(course.getTitle())
                    .append("\nMô tả chung: ").append(course.getDescription()).append("\n\n");

            for (Section section : course.getSections()) {
                courseContent.append("Phần: ").append(section.getTitle()).append("\n");
                for (Lesson lesson : section.getLessons()) {
                    // Với mỗi bài học, cố gắng lấy nội dung tốt nhất có thể
                    String lessonContent = (lesson.getContentText() != null && !lesson.getContentText().isBlank())
                            ? lesson.getContentText()
                            : (lesson.getDescription() != null ? lesson.getDescription() : "Bài học dạng " + lesson.getContentType());

                    courseContent.append("- Bài: ").append(lesson.getTitle())
                            .append(": ").append(lessonContent).append("\n");
                }
                courseContent.append("\n");
            }
            return courseContent.toString();
        } else {
            throw new IllegalArgumentException("A valid lesson or course must be provided for summarization.");
        }
    }

    private String buildChatContext(AiChatSession session) {
        StringBuilder context = new StringBuilder();

        if (session.getCourse() != null) {
            Course course = session.getCourse();
            context.append("Thông tin Khóa học: ").append(course.getTitle())
                    .append("\nMô tả khóa học: ").append(course.getDescription())
                    .append("\n\n");
        }

        if (session.getLesson() != null) {
            Lesson lesson = session.getLesson();
            context.append("Bài học hiện tại: ").append(lesson.getTitle());
            context.append("\nLoại tài liệu: ").append(lesson.getContentType()); // Cho AI biết loại

            if (lesson.getContentText() != null && !lesson.getContentText().isBlank()) {
                context.append("\nNội dung chi tiết: ").append(lesson.getContentText());
            } else {
                // Nếu là Video/Doc chưa có text, dùng mô tả
                context.append("\n(Bài học này là dạng ").append(lesson.getContentType())
                        .append(" và chưa có nội dung văn bản chi tiết. Dưới đây là mô tả bài học:)");

                if (lesson.getDescription() != null && !lesson.getDescription().isBlank()) {
                    context.append("\nMô tả bài học: ").append(lesson.getDescription());
                } else {
                    context.append("\n(Không có mô tả nào cho bài học này)");
                }
            }
            context.append("\n\n");
        }

        return context.toString();
    }

    @Transactional
    public Response summarizeCourse(Integer courseId, Integer ignoredLearnerId) { // [SỬA CODE] Đổi tên tham số để rõ ràng là không dùng
        try {
            // [SỬA CODE] Tự động lấy Learner từ Token
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new RuntimeException("Learner not found"));

            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            ContentSummary summary = createContentSummary(
                    course,
                    null,
                    learner.getId(), // Sử dụng ID từ token
                    generativeAiService.summarizeCourse(course),
                    SummaryTypes.course
            );

            ContentSummaryDto summaryDto = new ContentSummaryDto()
                    .setId(summary.getId())
                    .setSummaryContent(summary.getSummaryContent())
                    .setSummaryType(SummaryTypes.course);

            return new Response()
                    .setStatusCode(200)
                    .setMessage("Course summary generated successfully")
                    .setData(summaryDto);

        } catch (Exception e) {
            return new Response()
                    .setStatusCode(400)
                    .setMessage(e.getMessage());
        }
    }

    @Transactional
    public Response summarizeLesson(Integer lessonId, Integer ignoredLearnerId) { // [SỬA CODE] Đổi tên tham số để rõ ràng là không dùng
        try {
            // [SỬA CODE] Tự động lấy Learner từ Token
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new RuntimeException("Learner not found"));

            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));

            ContentSummary summary = createContentSummary(
                    null,
                    lesson,
                    learner.getId(), // Sử dụng ID từ token
                    generativeAiService.summarizeLesson(lesson),
                    SummaryTypes.lesson
            );

            ContentSummaryDto summaryDto = new ContentSummaryDto()
                    .setId(summary.getId())
                    .setSummaryContent(summary.getSummaryContent())
                    .setSummaryType(SummaryTypes.lesson);

            return new Response()
                    .setStatusCode(200)
                    .setMessage("Lesson summary generated successfully")
                    .setData(summaryDto);

        } catch (Exception e) {
            return new Response()
                    .setStatusCode(400)
                    .setMessage(e.getMessage());
        }
    }

    private ContentSummary createContentSummary(Course course, Lesson lesson, Integer learnerId,
                                                String summaryContent, SummaryTypes summaryType) {
        ContentSummary contentSummary = new ContentSummary();
        contentSummary.setCourse(course);
        contentSummary.setLesson(lesson);
        contentSummary.setSummaryType(summaryType);
        contentSummary.setSummaryContent(summaryContent);
        contentSummary.setIsAiGenerated(true);
        contentSummary.setWordCount(summaryContent.split("\\s+").length);

        if (learnerId != null) {
            Learner learner = learnerRepository.findById(learnerId)
                    .orElseThrow(() -> new RuntimeException("Learner not found"));
            contentSummary.setLearner(learner);
        }

        return contentSummaryRepository.save(contentSummary);
    }
}
// [END FULL CODE]