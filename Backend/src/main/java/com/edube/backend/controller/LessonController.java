package com.edube.backend.controller;

import com.edube.backend.dto.LessonDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
class LessonController {
    @Autowired
    LessonService lessonService;

    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('MENTOR')")
    public ResponseEntity<Response> uploadFile(@ModelAttribute LessonDto lesson, @RequestPart("file") List<MultipartFile> file) {
        Response response = lessonService.saveFile(lesson, file);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<Response> getLessonsBySection(@PathVariable Integer sectionId) {
        Response response = lessonService.getLessonsBySectionId(sectionId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonDto> getLessonById(@PathVariable Integer id) {
        return ResponseEntity.ok(lessonService.getLessonById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MENTOR')")
    public ResponseEntity<LessonDto> createLesson(@RequestBody LessonDto lessonDto) {
        return ResponseEntity.ok(lessonService.createLesson(lessonDto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MENTOR')")
    public ResponseEntity<LessonDto> updateLesson(@PathVariable Integer id, @RequestBody LessonDto lessonDto) {
        return ResponseEntity.ok(lessonService.updateLesson(id, lessonDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('MENTOR', 'ADMIN')")
    public ResponseEntity<Void> deleteLesson(@PathVariable Integer id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

}
