package com.edube.backend.controller;

import com.edube.backend.dto.Response;
import com.edube.backend.dto.SectionDto;
import com.edube.backend.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sections")
class SectionController {

    @Autowired
    private SectionService sectionService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('MENTOR', 'ADMIN')")
    public ResponseEntity<Response> createSection(@RequestBody SectionDto sectionDto) {
        Response response = sectionService.createSection(sectionDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<Response> getSectionByCourseId(@PathVariable Integer courseId) {
        Response response = sectionService.getSectionsByCourseId(courseId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('MENTOR', 'ADMIN')")
    public ResponseEntity<Response> updateSection(@RequestBody SectionDto sectionDto) {
        Response response = sectionService.updateSection(sectionDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @DeleteMapping("/{sectionId}")
    @PreAuthorize("hasAnyAuthority('MENTOR', 'ADMIN')")
    public ResponseEntity<Response> deleteSection(@PathVariable Integer sectionId) {
        Response response = sectionService.deleteSection(sectionId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
