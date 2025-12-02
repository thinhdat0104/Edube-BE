package com.edube.backend.service;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.EnrollmentDto;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.enums.EnrollmentStatus;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.CourseMapper;
import com.edube.backend.model.Course;
import com.edube.backend.model.Enrollment;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Payment;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.EnrollmentRepository;
import com.edube.backend.repository.LearnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final LearnerRepository learnerRepository;
    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    // ... (các phương thức khác giữ nguyên)

    /**
     * Ghi danh người dùng hiện tại vào một khóa học miễn phí.
     */
    @Transactional
    public EnrollmentDto enrollFreeCourse(Integer courseId) {
        // 1. Lấy thông tin người dùng đang đăng nhập
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Learner learner = learnerRepository.findByUser_Username(username)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found for username: " + username));

        // 2. Tìm khóa học và kiểm tra xem nó có thực sự miễn phí không
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        if (course.getPrice() != null && course.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("This course is not free.");
        }

        // 3. Sử dụng lại logic `createIfNotExists` để tạo enrollment
        Enrollment enrollment = createIfNotExists(courseId, learner.getId(), BigDecimal.ZERO);

        return convertToDto(enrollment);
    }


    public EnrollmentDto createEnrollment(EnrollmentDto enrollmentDto) {
        Learner learner = learnerRepository.findById(enrollmentDto.getLearner().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + enrollmentDto.getLearner().getId()));

        Course course = courseRepository.findById(enrollmentDto.getCourse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + enrollmentDto.getCourse().getId()));

        Enrollment enrollment = new Enrollment();
        enrollment.setLearner(learner);
        enrollment.setCourse(course);
        enrollment.setAmountPaid(enrollmentDto.getAmountPaid());

        enrollment.setStatus(enrollmentDto.getStatus() != null ? enrollmentDto.getStatus() : EnrollmentStatus.active);
        enrollment.setProgressPercentage(enrollmentDto.getProgressPercentage() != null ?
                enrollmentDto.getProgressPercentage() : BigDecimal.ZERO);
        enrollment.setLastAccessed(LocalDateTime.now());

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        return convertToDto(savedEnrollment);
    }

    public EnrollmentDto createEnrollmentFromPayment(Payment payment) {
        if (payment.getCourse() == null) {
            throw new IllegalArgumentException("Payment must be associated with a course to create an enrollment");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setLearner(payment.getLearner());
        enrollment.setCourse(payment.getCourse());
        enrollment.setAmountPaid(payment.getAmount());
        enrollment.setStatus(EnrollmentStatus.active);
        enrollment.setProgressPercentage(BigDecimal.ZERO);
        enrollment.setLastAccessed(LocalDateTime.now());

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        return convertToDto(savedEnrollment);
    }

    @Transactional(readOnly = true)
    public EnrollmentDto getEnrollment(Integer id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));
        return convertToDto(enrollment);
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentDto> getAllEnrollments(Pageable pageable) {
        return enrollmentRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getEnrollmentsByLearnerId(Integer learnerId) {
        return enrollmentRepository.findByLearnerId(learnerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getEnrollmentsByCourseId(Integer courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public EnrollmentDto updateEnrollmentStatus(Integer id, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));

        enrollment.setStatus(status);

        if (status == EnrollmentStatus.completed) {
            enrollment.setCompletedAt(LocalDateTime.now());
            enrollment.setProgressPercentage(new BigDecimal("100.00"));
        }

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        return convertToDto(updatedEnrollment);
    }

    public EnrollmentDto updateEnrollmentProgress(Integer id, BigDecimal progressPercentage) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));

        enrollment.setProgressPercentage(progressPercentage);
        enrollment.setLastAccessed(LocalDateTime.now());

        if (progressPercentage.compareTo(new BigDecimal("100.00")) >= 0) {
            enrollment.setStatus(EnrollmentStatus.completed);
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        return convertToDto(updatedEnrollment);
    }

    public EnrollmentDto updateLastAccessed(Integer id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));

        enrollment.setLastAccessed(LocalDateTime.now());

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        return convertToDto(updatedEnrollment);
    }

    public void deleteEnrollment(Integer id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    private EnrollmentDto convertToDto(Enrollment enrollment) {
        EnrollmentDto dto = new EnrollmentDto();

        dto.setId(enrollment.getId());

        LearnerDto learnerDto = new LearnerDto();
        learnerDto.setId(enrollment.getLearner().getId());
        dto.setLearner(learnerDto);

        if (enrollment.getCourse() != null) {
            dto.setCourse(courseMapper.toDto(enrollment.getCourse(), null));
        }

        dto.setAmountPaid(enrollment.getAmountPaid());
        dto.setEnrollmentDate(enrollment.getEnrollmentDate());
        dto.setStatus(enrollment.getStatus());
        dto.setProgressPercentage(enrollment.getProgressPercentage());
        dto.setLastAccessed(enrollment.getLastAccessed());
        dto.setCompletedAt(enrollment.getCompletedAt());

        return dto;
    }

    @Transactional
    public Enrollment createIfNotExists(Integer courseId, Integer learnerId, BigDecimal amountPaid) {
        Optional<Enrollment> existingEnrollment = enrollmentRepository.findByLearnerIdAndCourseIdAndStatusIn(learnerId, courseId, Collections.singletonList("active"));

        if (existingEnrollment.isPresent()) {
            return existingEnrollment.get();
        }

        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + learnerId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Enrollment enrollment = new Enrollment();
        enrollment.setLearner(learner);
        enrollment.setCourse(course);
        enrollment.setAmountPaid(amountPaid);
        enrollment.setStatus(EnrollmentStatus.active);
        enrollment.setProgressPercentage(BigDecimal.ZERO);
        enrollment.setLastAccessed(LocalDateTime.now());

        return enrollmentRepository.save(enrollment);
    }
}