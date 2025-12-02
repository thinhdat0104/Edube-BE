package com.edube.backend.controller;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<Page<CourseDto>> getAllCourses(Pageable pageable) {
        return ResponseEntity.ok(courseService.getAllCourses(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourseById(@PathVariable Integer id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PostMapping
//    @PreAuthorize("hasAuthority('MENTOR')")
    public ResponseEntity<CourseDto> createCourse(@Valid @RequestBody CourseDto courseDto) {
        CourseDto createdCourse = courseService.createCourse(courseDto);
        return new ResponseEntity<>(createdCourse, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
//    @PreAuthorize("hasRole('MENTOR') and @courseSecurityService.isCourseOwner(#id, principal)")
    public ResponseEntity<CourseDto> updateCourse(@PathVariable Integer id,
                                                  @Valid @RequestBody CourseDto courseDto) {
        return ResponseEntity.ok(courseService.updateCourse(id, courseDto));
    }

    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('MENTOR') and @courseSecurityService.isCourseOwner(#id, principal)")
    public ResponseEntity<Void> deleteCourse(@PathVariable Integer id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mentors/{mentorId}")
    public ResponseEntity<Response> getCoursesByMentorId(@PathVariable Integer mentorId,
                                                         Pageable pageable) {
        Response response = courseService.getCoursesByMentorId(mentorId, pageable);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // Endpoint mới được thêm vào
    @GetMapping("/mentors/{mentorId}/active")
    public ResponseEntity<Response> getAllActiveCourseByMentorId(@PathVariable Integer mentorId,
                                                                 Pageable pageable) {
        Response response = courseService.getAllActiveCourseByMentorId(mentorId, pageable);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/{courseId}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> approveCourse(@PathVariable Integer courseId) {
        Response response = courseService.approveCourse(courseId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}