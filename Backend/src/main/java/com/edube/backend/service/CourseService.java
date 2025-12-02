package com.edube.backend.service;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.CourseMapper;
import com.edube.backend.model.Course;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Mentor;
import com.edube.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final MentorRepository mentorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final LearnerRepository learnerRepository;
    private final CourseMapper courseMapper;


    public Page<CourseDto> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable)
                .map(course -> courseMapper.toDto(course, null));
    }

    public CourseDto getCourseById(Integer id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        AtomicReference<Double> courseProgress = new AtomicReference<>(0.0);
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<Learner> learnerOpt = learnerRepository.findByUser_Username(username);

            if (learnerOpt.isPresent()) {
                enrollmentRepository.findByLearnerIdAndCourseIdAndStatusIn(
                        learnerOpt.get().getId(), id, Collections.singletonList("active")
                ).ifPresent(enrollment -> {
                    Double progress = lessonProgressRepository.getAverageCompletionByEnrollmentId(enrollment.getId());
                    if (progress != null) {
                        courseProgress.set(progress);
                    }
                });
            }
        } catch (Exception e) {
            // Bỏ qua lỗi, tiến độ sẽ là 0.0
        }

        return courseMapper.toDto(course, courseProgress.get());
    }

    @Transactional
    public CourseDto createCourse(CourseDto courseDto) {
        Course course = new Course();
        return saveCourse(course, courseDto);
    }

    @Transactional
    public CourseDto updateCourse(Integer id, CourseDto courseDto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return saveCourse(course, courseDto);
    }

    @Transactional
    public void deleteCourse(Integer id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        course.setStatus(AvailableStatus.inactive);
        courseRepository.save(course);
    }

    private CourseDto saveCourse(Course course, CourseDto courseDto) {
        Mentor mentor = mentorRepository.findById(courseDto.getMentor().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentor not found"));

        course.setMentor(mentor);
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        course.setPrice(courseDto.getPrice());
        course.setThumbnailUrl(courseDto.getThumbnailUrl());
        course.setLevel(courseDto.getLevel());
        course.setCategory(courseDto.getCategory());
        course.setTags(courseDto.getTags());
        course.setIsPremium(courseDto.getIsPremium());
        course.setTotalLessons(courseDto.getTotalLessons());
        course.setDurationHours(courseDto.getDurationHours());

        Course savedCourse = courseRepository.save(course);
        return courseMapper.toDto(savedCourse, null);
    }

    public Response getCoursesByMentorId(Integer mentorId, Pageable pageable) {
        Response response = new Response();
        try {
            Mentor mentor = mentorRepository.findById(mentorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Mentor not found with id: " + mentorId));

            Page<CourseDto> courses = courseRepository.findByMentorId(mentor.getId(), pageable)
                    .map(course -> courseMapper.toDto(course, null));

            response.setStatusCode(200);
            response.setMessage("Courses retrieved successfully");
            response.setCourses(courses.getContent());
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    // Cập nhật phương thức này
    public Response getAllActiveCourseByMentorId(Integer mentorId, Pageable pageable) {
        Response response = new Response();
        try {
            if (!mentorRepository.existsById(mentorId)) {
                throw new ResourceNotFoundException("Mentor not found with id: " + mentorId);
            }

            Page<CourseDto> courses = courseRepository.findByMentorIdAndStatusOrderByCreatedAtDesc(mentorId, AvailableStatus.active, pageable)
                    .map(course -> courseMapper.toDto(course, null));

            long totalActiveCourses = courseRepository.countByMentorIdAndStatus(mentorId, AvailableStatus.active);

            // Gọi đúng phương thức để đếm số học viên duy nhất
            long totalLearners = enrollmentRepository.countDistinctLearnersByMentorAndCourseStatus(mentorId, AvailableStatus.active);

            response.setStatusCode(200);
            response.setMessage("Active courses retrieved successfully");
            response.setCourses(courses.getContent());
            response.setTotalActiveCourses((int) totalActiveCourses);
            response.setTotalLearners((int) totalLearners); // Gán vào đúng trường
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response approveCourse(Integer courseId) {
        Response response = new Response();
        try {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

            if (course.getStatus() == AvailableStatus.active) {
                throw new IllegalArgumentException("Course is already approved");
            } else if (course.getStatus() == AvailableStatus.deleted) {
                throw new IllegalArgumentException("Course not found with id: " + courseId);
            }

            course.setStatus(AvailableStatus.active);
            courseRepository.save(course);

            response.setStatusCode(200);
            response.setMessage("Course approved successfully");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }
}