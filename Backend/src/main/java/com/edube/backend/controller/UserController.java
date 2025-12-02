package com.edube.backend.controller;

import com.edube.backend.dto.*;
import com.edube.backend.service.AuthService;
import com.edube.backend.service.LearnerService;
import com.edube.backend.service.MentorService;
import com.edube.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private LearnerService learnerService;

    @Autowired
    private MentorService mentorService;

    @PostMapping("/auth/create-user")
    public ResponseEntity<Response> createUser(@RequestBody UserDto userDto) {
        Response response = userService.createUser(userDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/public/login")
    public ResponseEntity<Response> login(@RequestBody Response userDto) {
        Response response = authService.login(userDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/auth/change-password-request")
    public ResponseEntity<Response> changePasswordRequest(@RequestBody ChangePasswordRequest changePasswordRequest) {
        Response response = authService.changePasswordRequest(changePasswordRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PutMapping("/auth/change-password")
    public ResponseEntity<Response> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest) {
        Response response = authService.changePassword(changePasswordRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/public/get-info")
    public ResponseEntity<Response> getUserInfo(@RequestParam String username) {
        Response response = userService.getUserInformation(username);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PutMapping("/user/upload-avatar")
    @PreAuthorize("principal.username == #username")
    public ResponseEntity<Response> uploadAvatar(@RequestPart("username") String username, @RequestPart("file") MultipartFile file) {
        Response response = userService.uploadAvatar(username, file);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Response> getProfile(@RequestParam("username") String  username) {
        Response response = userService.getMyProfile(username);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Create a new Learner
     * POST /api/learners
     */
    @PostMapping("/auth/learners")
    public ResponseEntity<LearnerDto> createLearner(@Valid @RequestBody LearnerDto learnerDto) {
        LearnerDto createdLearner = learnerService.createLearner(learnerDto);
        return new ResponseEntity<>(createdLearner, HttpStatus.CREATED);
    }

    @PostMapping("/auth/mentors")
    public ResponseEntity<Response> createMentor(@RequestBody MentorDto mentorDto) {
        Response response = mentorService.createMentor(mentorDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
