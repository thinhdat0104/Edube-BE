package com.edube.backend.controller;
import com.edube.backend.dto.AiChatMessageDto;
import com.edube.backend.dto.ContentSummaryDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiService aiService;

    @PostMapping("/chat")
    @PreAuthorize("hasAnyAuthority('LEARNER', 'MENTOR', 'ADMIN')")
    public ResponseEntity<Response> chat(@RequestBody AiChatMessageDto chatMessageDto) {
        try {
            Response response = aiService.chat(chatMessageDto);
            return ResponseEntity.status(response.getStatusCode()).body(response);
        } catch (Exception e) {
            Response errorResponse = new Response();
            errorResponse.setStatusCode(400);
            errorResponse.setMessage(e.getMessage());
            return ResponseEntity.status(400).body(errorResponse);
        }
    }


    @PostMapping("/summarize")
    @PreAuthorize("hasAnyAuthority('LEARNER', 'MENTOR', 'ADMIN')")
    public ResponseEntity<Response> summarize(@RequestBody ContentSummaryDto summaryDto) {
        Response response = aiService.summarize(summaryDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/summarize/course/{courseId}")
    @PreAuthorize("hasAnyAuthority('LEARNER', 'MENTOR', 'ADMIN')")
    public ResponseEntity<Response> summarizeCourse(
            @PathVariable Integer courseId,
            @RequestParam(required = false) Integer learnerId) {
        Response response = aiService.summarizeCourse(courseId, learnerId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/summarize/lesson/{lessonId}")
    @PreAuthorize("hasAnyAuthority('LEARNER', 'MENTOR', 'ADMIN')")
    public ResponseEntity<Response> summarizeLesson(
            @PathVariable Integer lessonId,
            @RequestParam(required = false) Integer learnerId) {
        Response response = aiService.summarizeLesson(lessonId, learnerId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

}
