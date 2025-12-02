package com.edube.backend.controller;

import com.edube.backend.dto.LessonProgressDto;
import com.edube.backend.service.LessonProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lesson-progress")
@RequiredArgsConstructor
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;

    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<List<LessonProgressDto>> getByEnrollment(@PathVariable Integer enrollmentId) {
        return ResponseEntity.ok(lessonProgressService.getProgressByEnrollment(enrollmentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonProgressDto> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(lessonProgressService.getById(id));
    }

    @PostMapping
    public ResponseEntity<LessonProgressDto> create(@RequestBody LessonProgressDto progressDto) {
        return ResponseEntity.ok(lessonProgressService.createProgress(progressDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LessonProgressDto> update(@PathVariable Integer id,
                                                    @RequestBody LessonProgressDto progressDto) {
        return ResponseEntity.ok(lessonProgressService.updateProgress(id, progressDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        lessonProgressService.deleteProgress(id);
        return ResponseEntity.noContent().build();
    }

    //tracking
    @GetMapping("/course-progress/{enrollmentId}")
    public ResponseEntity<Double> getCourseProgress(@PathVariable Integer enrollmentId) {
        return ResponseEntity.ok(lessonProgressService.getCourseProgress(enrollmentId));
    }

    @PutMapping("/{id}/time-spent")
    public ResponseEntity<LessonProgressDto> updateTimeSpent(
            @PathVariable Integer id,
            @RequestParam Integer additionalMinutes) {
        return ResponseEntity.ok(lessonProgressService.updateTimeSpent(id, additionalMinutes));
    }

    @GetMapping("/learner/{learnerId}")
    public ResponseEntity<List<LessonProgressDto>> getLearnerProgress(@PathVariable Integer learnerId) {
        return ResponseEntity.ok(lessonProgressService.getLearnerProgress(learnerId));
    }

    @GetMapping("/check-completion")
    public ResponseEntity<Boolean> checkLessonCompletion(
            @RequestParam Integer enrollmentId,
            @RequestParam Integer lessonId) {
        return ResponseEntity.ok(lessonProgressService.checkLessonCompletion(enrollmentId, lessonId));
    }

}

