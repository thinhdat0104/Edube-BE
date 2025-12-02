package com.edube.backend.controller;

import com.edube.backend.dto.EnrollmentDto;
import com.edube.backend.enums.EnrollmentStatus;
import com.edube.backend.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /**
     * Ghi danh vào khóa học miễn phí
     * POST /api/enrollments/free
     */
    @PostMapping("/free")
    @PreAuthorize("hasAuthority('LEARNER')")
    public ResponseEntity<EnrollmentDto> enrollFreeCourse(@RequestBody Map<String, Integer> payload) {
        Integer courseId = payload.get("courseId");
        if (courseId == null) {
            return ResponseEntity.badRequest().build();
        }
        EnrollmentDto enrollment = enrollmentService.enrollFreeCourse(courseId);
        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }

    @PostMapping
    public ResponseEntity<EnrollmentDto> createEnrollment(@Valid @RequestBody EnrollmentDto enrollmentDto) {
        EnrollmentDto createdEnrollment = enrollmentService.createEnrollment(enrollmentDto);
        return new ResponseEntity<>(createdEnrollment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentDto> getEnrollment(@PathVariable Integer id) {
        EnrollmentDto enrollment = enrollmentService.getEnrollment(id);
        return ResponseEntity.ok(enrollment);
    }

    @GetMapping
    public ResponseEntity<Page<EnrollmentDto>> getAllEnrollments(Pageable pageable) {
        Page<EnrollmentDto> enrollments = enrollmentService.getAllEnrollments(pageable);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/learner/{learnerId}")
    public ResponseEntity<List<EnrollmentDto>> getEnrollmentsByLearnerId(@PathVariable Integer learnerId) {
        List<EnrollmentDto> enrollments = enrollmentService.getEnrollmentsByLearnerId(learnerId);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentDto>> getEnrollmentsByCourseId(@PathVariable Integer courseId) {
        List<EnrollmentDto> enrollments = enrollmentService.getEnrollmentsByCourseId(courseId);
        return ResponseEntity.ok(enrollments);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EnrollmentDto> updateEnrollmentStatus(
            @PathVariable Integer id,
            @RequestParam EnrollmentStatus status) {
        EnrollmentDto updatedEnrollment = enrollmentService.updateEnrollmentStatus(id, status);
        return ResponseEntity.ok(updatedEnrollment);
    }

    @PatchMapping("/{id}/progress")
    public ResponseEntity<EnrollmentDto> updateEnrollmentProgress(
            @PathVariable Integer id,
            @RequestParam BigDecimal progressPercentage) {
        EnrollmentDto updatedEnrollment = enrollmentService.updateEnrollmentProgress(id, progressPercentage);
        return ResponseEntity.ok(updatedEnrollment);
    }

    @PatchMapping("/{id}/access")
    public ResponseEntity<EnrollmentDto> updateLastAccessed(@PathVariable Integer id) {
        EnrollmentDto updatedEnrollment = enrollmentService.updateLastAccessed(id);
        return ResponseEntity.ok(updatedEnrollment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Integer id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}