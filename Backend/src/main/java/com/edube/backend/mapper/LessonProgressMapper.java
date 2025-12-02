// [START SỬA CODE]
package com.edube.backend.mapper;

import com.edube.backend.dto.EnrollmentDto;
import com.edube.backend.dto.LessonDto;
import com.edube.backend.dto.LessonProgressDto;
import com.edube.backend.model.LessonProgress;
import org.springframework.stereotype.Component;

@Component
public class LessonProgressMapper {
    public LessonProgressDto toDto(LessonProgress progress) {
        if (progress == null) return null;

        // Thêm logic map Enrollment (chỉ lấy ID)
        EnrollmentDto enrollmentDto = null;
        if (progress.getEnrollment() != null) {
            enrollmentDto = new EnrollmentDto()
                    .setId(progress.getEnrollment().getId());
        }

        // Thêm logic map Lesson (lấy ID và Title)
        LessonDto lessonDto = null;
        if (progress.getLesson() != null) {
            lessonDto = new LessonDto()
                    .setId(progress.getLesson().getId())
                    .setTitle(progress.getLesson().getTitle());
            // Bạn có thể thêm các trường khác của LessonDto nếu cần
        }

        return new LessonProgressDto()
                .setId(progress.getId())
                .setEnrollment(enrollmentDto) // Gán DTO enrollment
                .setLesson(lessonDto) // Gán DTO lesson
                .setIsCompleted(progress.getIsCompleted())
                .setTimeSpentMinutes(progress.getTimeSpentMinutes())
                .setCompletionPercentage(progress.getCompletionPercentage())
                .setStartedAt(progress.getStartedAt())
                .setCompletedAt(progress.getCompletedAt())
                .setLastAccessed(progress.getLastAccessed());
    }


    public LessonProgress toEntity(LessonProgressDto dto) {
        if (dto == null) return null;

        LessonProgress progress = new LessonProgress();
        updateEntityFromDto(dto, progress);
        return progress;
    }

    public void updateEntityFromDto(LessonProgressDto dto, LessonProgress progress) {
        if (dto == null || progress == null) return;

        if (dto.getIsCompleted() != null) progress.setIsCompleted(dto.getIsCompleted());
        if (dto.getTimeSpentMinutes() != null) progress.setTimeSpentMinutes(dto.getTimeSpentMinutes());
        if (dto.getCompletionPercentage() != null) progress.setCompletionPercentage(dto.getCompletionPercentage());
        if (dto.getStartedAt() != null) progress.setStartedAt(dto.getStartedAt());
        if (dto.getCompletedAt() != null) progress.setCompletedAt(dto.getCompletedAt());
        // lastAccessed is handled by @UpdateTimestamp
        // Service sẽ xử lý việc gán lesson và enrollment khi tạo/cập nhật
    }

}
// [END SỬA CODE]