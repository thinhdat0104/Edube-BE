package com.edube.backend.service;

import com.edube.backend.dto.LessonProgressDto;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.LessonProgressMapper;
import com.edube.backend.model.Enrollment;
import com.edube.backend.model.Lesson;
import com.edube.backend.model.LessonProgress;
import com.edube.backend.repository.EnrollmentRepository;
import com.edube.backend.repository.LessonProgressRepository;
import com.edube.backend.repository.LessonRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
// --- START: SỬA CODE ---
// Đảm bảo bạn đã import Optional
import java.util.Optional;
// --- END: SỬA CODE ---
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LessonProgressService {
    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonProgressMapper lessonProgressMapper;

    @Transactional
    public List<LessonProgressDto> getProgressByEnrollment(Integer enrollmentId) {
        return lessonProgressRepository.findByEnrollmentId(enrollmentId)
                .stream()
                .map(lessonProgressMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public LessonProgressDto getById(Integer id) {
        LessonProgress progress = lessonProgressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LessonProgress not found"));
        return lessonProgressMapper.toDto(progress);
    }

    @Transactional
    public LessonProgressDto createProgress(LessonProgressDto dto) {
        // --- START: SỬA CODE (Logic "Get-or-Create") ---
        // 1. Kiểm tra xem progress đã tồn tại cho enrollment và lesson này chưa
        Optional<LessonProgress> existingProgressOpt = lessonProgressRepository.findByEnrollmentIdAndLessonId(
                dto.getEnrollment().getId(),
                dto.getLesson().getId()
        );

        // 2. Nếu đã tồn tại, trả về progress đó ngay lập tức, không tạo mới
        if (existingProgressOpt.isPresent()) {
            return lessonProgressMapper.toDto(existingProgressOpt.get());
        }
        // --- END: SỬA CODE ---

        // 3. Nếu chưa tồn tại, mới tiến hành tạo mới
        Enrollment enrollment = enrollmentRepository.findById(dto.getEnrollment().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        Lesson lesson = lessonRepository.findById(dto.getLesson().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        LessonProgress progress = lessonProgressMapper.toEntity(dto);
        progress.setEnrollment(enrollment);
        progress.setLesson(lesson);
        progress.setStartedAt(LocalDateTime.now());

        progress = lessonProgressRepository.save(progress);
        return lessonProgressMapper.toDto(progress);
    }

    @Transactional
    public LessonProgressDto updateProgress(Integer id, LessonProgressDto dto) {
        LessonProgress existingProgress = lessonProgressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LessonProgress not found"));

        lessonProgressMapper.updateEntityFromDto(dto, existingProgress);

        if (Boolean.TRUE.equals(dto.getIsCompleted()) && existingProgress.getCompletedAt() == null) {
            existingProgress.setCompletedAt(LocalDateTime.now());
        }

        existingProgress = lessonProgressRepository.save(existingProgress);
        return lessonProgressMapper.toDto(existingProgress);
    }

    @Transactional
    public void deleteProgress(Integer id) {
        if (!lessonProgressRepository.existsById(id)) {
            throw new ResourceNotFoundException("LessonProgress not found");
        }
        lessonProgressRepository.deleteById(id);
    }

    //tracking progress
    @Transactional
    public Double getCourseProgress(Integer enrollmentId) {
        return lessonProgressRepository.getAverageCompletionByEnrollmentId(enrollmentId);
    }

    @Transactional
    public LessonProgressDto updateTimeSpent(Integer progressId, Integer additionalMinutes) {
        LessonProgress progress = lessonProgressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("LessonProgress not found"));

        progress.setTimeSpentMinutes(progress.getTimeSpentMinutes() + additionalMinutes);

        // Update completion percentage based on lesson duration
        if (progress.getLesson().getDurationMinutes() > 0) {
            BigDecimal percentage = BigDecimal.valueOf(progress.getTimeSpentMinutes())
                    .divide(BigDecimal.valueOf(progress.getLesson().getDurationMinutes()), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            progress.setCompletionPercentage(percentage.min(BigDecimal.valueOf(100)));
        }

        return lessonProgressMapper.toDto(lessonProgressRepository.save(progress));
    }

    @Transactional
    public List<LessonProgressDto> getLearnerProgress(Integer learnerId) {
        return lessonProgressRepository.findByEnrollmentId(learnerId)
                .stream()
                .map(lessonProgressMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public Boolean checkLessonCompletion(Integer enrollmentId, Integer lessonId) {
        return lessonProgressRepository.findByEnrollmentIdAndLessonId(enrollmentId, lessonId)
                .map(LessonProgress::getIsCompleted)
                .orElse(false);
    }

}