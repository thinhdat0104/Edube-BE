package com.edube.backend.controller;

import com.edube.backend.dto.MentorDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.MentorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mentors")
public class MentorController {

    @Autowired
    private MentorService mentorService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> getAllMentors(Pageable pageable) {
        Response response = mentorService.getAllMentors(pageable);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PutMapping("/{mentorId}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> approveMentor(@PathVariable Integer mentorId) {
        Response response = mentorService.approveMentor(mentorId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // --- THÊM ENDPOINT MỚI ---
    @GetMapping("/{mentorId}/learners")
//    @PreAuthorize("hasAnyAuthority('MENTOR', 'ADMIN')")
    public ResponseEntity<Response> getAllLearnersByMentorId(
            @PathVariable Integer mentorId,
            Pageable pageable) {
        Response response = mentorService.getAllLearnersByMentorId(mentorId, pageable);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
    // --- KẾT THÚC ---
}
