package com.edube.backend.mapper;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.MentorDto;
import com.edube.backend.dto.UserDto;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Course;
import com.edube.backend.model.User;
import com.edube.backend.repository.CourseReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CourseMapper {

    private final SectionMapper sectionMapper;
    private final CourseReviewRepository courseReviewRepository;

    public CourseDto toDto(Course course, Double courseProgress) {
        if (course == null) {
            return null;
        }

        CourseDto courseDto = new CourseDto();

        // 1. Map thông tin cơ bản của khóa học
        courseDto.setId(course.getId());
        courseDto.setTitle(course.getTitle());
        courseDto.setDescription(course.getDescription());
        courseDto.setPrice(course.getPrice());
        courseDto.setThumbnailUrl(course.getThumbnailUrl());
        courseDto.setLevel(course.getLevel());
        courseDto.setCategory(course.getCategory());
        courseDto.setTags(course.getTags());
        courseDto.setStatus(course.getStatus());
        courseDto.setIsPremium(course.getIsPremium());
        courseDto.setCreatedAt(course.getCreatedAt());
        courseDto.setUpdatedAt(course.getUpdatedAt());

        // 2. Map thông tin Mentor
        if (course.getMentor() != null) {
            User mentorUser = course.getMentor().getUser();
            MentorDto mentorDto = new MentorDto()
                    .setId(course.getMentor().getId())
                    .setUser(new UserDto().setUsername(mentorUser.getUsername()).setFullName(mentorUser.getFullName()));
            courseDto.setMentor(mentorDto);
        }

        // 3. Lấy và map danh sách Sections và Lessons
        if (course.getSections() != null) {
            courseDto.setSections(course.getSections().stream()
                    .map(sectionMapper::toDto) // Sử dụng instance sectionMapper
                    .collect(Collectors.toList()));
        }

        // 4. Tính tổng số học viên
        if(course.getEnrollments() != null){
            courseDto.setTotalStudents(course.getEnrollments().size());
        } else {
            courseDto.setTotalStudents(0);
        }

        // 5. Gán tiến độ khóa học
        courseDto.setCourseProgress(courseProgress);

        // 6. Tự động tính toán tổng thời lượng và tổng số bài học
        int totalLessons = 0;
        int totalMinutes = 0;
        if (course.getSections() != null) {
            for (var section : course.getSections()) {
                if (section.getLessons() != null) {
                    totalLessons += section.getLessons().size();
                    totalMinutes += section.getLessons().stream()
                            .mapToInt(lesson -> lesson.getDurationMinutes() != null ? lesson.getDurationMinutes() : 0)
                            .sum();
                }
            }
        }

        courseDto.setTotalLessons(totalLessons);
        courseDto.setDurationHours((int) Math.ceil((double) totalMinutes / 60));

        // 7. Tính tổng số section
        if (course.getSections() != null) {
            courseDto.setTotalSections(course.getSections().size());
        } else {
            courseDto.setTotalSections(0);
        }

        // 8. Calculate average rating from active reviews only
        Double averageRating = courseReviewRepository.calculateAverageRatingByCourseIdAndStatus(
                course.getId(),
                AvailableStatus.active
        );
        if (averageRating != null) {
            // Round to 2 decimal places using BigDecimal for precision
            java.math.BigDecimal bd = new java.math.BigDecimal(averageRating);
            bd = bd.setScale(2, java.math.RoundingMode.HALF_UP);
            courseDto.setAverageRating(bd.doubleValue());
        } else {
            courseDto.setAverageRating(0.0);
        }

        // 9. Count total active reviews
        Long totalReviews = courseReviewRepository.countByCourseIdAndStatus(
                course.getId(),
                AvailableStatus.active
        );
        courseDto.setTotalReviews(totalReviews != null ? totalReviews : 0L);

        return courseDto;
    }
}