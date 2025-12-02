
package com.edube.backend.service;

import com.edube.backend.model.Course;
import com.edube.backend.model.Lesson;
import com.edube.backend.model.Section;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
@Slf4j
public class GenerativeAiService {
    private final WebClient webClient;
    private final String apiKey;
    private final String modelName;
    private final Map<String, String> conversationHistory;
    private final ObjectMapper objectMapper;
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    public GenerativeAiService(
            @Value("${gcp.api-key}") String apiKey,
            @Value("${gcp.gemini.model}") String modelName) {
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.conversationHistory = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.webClient = WebClient.builder().build();
        log.info("Initializing Gemini AI with model: {}", modelName);
    }

    public String generateChat(String sessionId, String userMessage, String context) {
        try {
            log.info("Generating chat response for session: {}", sessionId);
            String conversationContext = conversationHistory.getOrDefault(sessionId, "");
            String fullPrompt = buildPrompt(context, userMessage, conversationContext);

            String response = callGeminiApi(fullPrompt);

            // Update conversation history
            conversationHistory.put(sessionId,
                    conversationContext + "\nUser: " + userMessage + "\nAI: " + response);

            return response;
        } catch (Exception e) {
            log.error("Failed to generate chat response: ", e);
            throw new RuntimeException("Failed to generate chat response: " + e.getMessage());
        }
    }

    private String callGeminiApi(String prompt) {
        try {
            String url = String.format(GEMINI_API_URL, modelName);

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    )
            );

            String response = webClient.post()
                    .uri(url + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode jsonNode = objectMapper.readTree(response);
            return extractTextFromResponse(jsonNode);
        } catch (Exception e) {
            log.error("Error calling Gemini API: ", e);
            throw new RuntimeException("Failed to call Gemini API: " + e.getMessage());
        }
    }

    private String extractTextFromResponse(JsonNode response) {
        try {
            return response.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            log.error("Error extracting text from response: ", e);
            throw new RuntimeException("Failed to parse API response");
        }
    }

    // [START SỬA CODE]
    private String buildPrompt(String context, String userMessage, String conversationHistory) {
        StringBuilder prompt = new StringBuilder();

        // Thêm dòng này để ép buộc AI trả lời bằng Tiếng Việt
        prompt.append("Bạn là một trợ lý giáo dục thông minh. Hãy trả lời các câu hỏi và tương tác với người dùng hoàn toàn bằng Tiếng Việt.\n\n");

        if (context != null && !context.isEmpty()) {
            prompt.append("Thông tin ngữ cảnh:\n").append(context).append("\n\n"); // Sửa Context -> Thông tin ngữ cảnh
        }
        if (conversationHistory != null && !conversationHistory.isEmpty()) {
            prompt.append("Lịch sử trò chuyện:\n").append(conversationHistory).append("\n\n"); // Sửa Previous conversation -> Lịch sử trò chuyện
        }
        prompt.append("Người dùng: ").append(userMessage); // Sửa User -> Người dùng
        return prompt.toString();
    }
// [END SỬA CODE]

    public String generateContent(String prompt) {
        return callGeminiApi(prompt);
    }

    // [START SỬA CODE]
    public String summarizeText(String text) {
        String prompt = "Hãy tóm tắt văn bản sau đây bằng Tiếng Việt:\n\n" + text;
        return generateContent(prompt);
    }
// [END SỬA CODE]

    // [START SỬA CODE]
    public String summarizeCourse(Course course) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Vui lòng cung cấp một bản tóm tắt toàn diện về khóa học này bằng Tiếng Việt:\n\n");
        prompt.append("Tên khóa học: ").append(course.getTitle()).append("\n");
        prompt.append("Mô tả: ").append(course.getDescription()).append("\n\n");
        prompt.append("Cấu trúc khóa học:\n");

        for (Section section : course.getSections()) {
            prompt.append("\nPhần: ").append(section.getTitle()).append("\n");
            for (Lesson lesson : section.getLessons()) {
                prompt.append("- Bài học: ").append(lesson.getTitle()).append("\n");
                prompt.append("  Nội dung: ").append(lesson.getContentText()).append("\n");
            }
        }

        prompt.append("\nHãy tạo một bản tóm tắt chi tiết bằng Tiếng Việt bao gồm:\n");
        prompt.append("1. Mục tiêu chính của khóa học\n");
        prompt.append("2. Các chủ đề chính được đề cập\n");
        prompt.append("3. Kết quả học tập\n");
        prompt.append("4. Những điểm nổi bật của khóa học\n");

        return generateContent(prompt.toString());
    }
// [END SỬA CODE]

    // [START SỬA CODE]
    public String summarizeLesson(Lesson lesson) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Vui lòng cung cấp một bản tóm tắt chi tiết về bài học này bằng Tiếng Việt:\n\n");
        prompt.append("Tiêu đề bài học: ").append(lesson.getTitle()).append("\n");
        prompt.append("Nội dung:\n").append(lesson.getContentText()).append("\n\n");

        prompt.append("Hãy tạo một bản tóm tắt toàn diện bằng Tiếng Việt bao gồm:\n");
        prompt.append("1. Các khái niệm chính và điểm mấu chốt\n");
        prompt.append("2. Các định nghĩa hoặc thuật ngữ quan trọng\n");
        prompt.append("3. Những điều cốt lõi cần ghi nhớ\n");
        prompt.append("4. Ứng dụng thực tế (nếu có)\n");

        return generateContent(prompt.toString());
    }
// [END SỬA CODE]
}
