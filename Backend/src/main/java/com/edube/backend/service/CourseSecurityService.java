package com.edube.backend.service;

import com.edube.backend.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourseSecurityService {
    private final CourseRepository courseRepository;

    public boolean isCourseOwner(Integer courseId, UserDetails userDetails) {
        return courseRepository.findById(courseId)
                .map(course -> course.getMentor().getUser().getUsername().equals(userDetails.getUsername()))
                .orElse(false);
    }
}