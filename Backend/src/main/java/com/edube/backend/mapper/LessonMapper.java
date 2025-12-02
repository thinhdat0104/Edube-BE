package com.edube.backend.mapper;

import com.edube.backend.dto.LessonDto;
import com.edube.backend.dto.SectionDto;
import com.edube.backend.model.Lesson;
import com.edube.backend.model.Section;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {

    public LessonDto toDto(Lesson lesson) { // Bỏ từ khóa "static"
        if (lesson == null) return null;

        SectionDto sectionDto = null;
        if (lesson.getSection() != null) {
            sectionDto = new SectionDto()
                    .setId(lesson.getSection().getId())
                    .setTitle(lesson.getSection().getTitle());
        }

        return new LessonDto()
                .setId(lesson.getId())
                .setSection(sectionDto)
                .setTitle(lesson.getTitle())
                .setDescription(lesson.getDescription())
                .setContentType(lesson.getContentType())
                .setContentUrl(lesson.getContentUrl())
                .setContentText(lesson.getContentText())
                .setOrderIndex(lesson.getOrderIndex())
                .setDurationMinutes(lesson.getDurationMinutes())
                .setCreatedAt(lesson.getCreatedAt())
                .setUpdatedAt(lesson.getUpdatedAt());
    }

    public Lesson toEntity(LessonDto dto) { // Bỏ từ khóa "static"
        if (dto == null) return null;

        Lesson lesson = new Lesson();
        updateEntityFromDto(dto, lesson);
        return lesson;
    }

    public void updateEntityFromDto(LessonDto dto, Lesson lesson) { // Bỏ từ khóa "static"
        if (dto == null || lesson == null) return;

        if (dto.getSection() != null) {
            Section section = new Section();
            section.setId(dto.getSection().getId());
            lesson.setSection(section);
        }
        if (dto.getTitle() != null) lesson.setTitle(dto.getTitle());
        if (dto.getDescription() != null) lesson.setDescription(dto.getDescription());
        if (dto.getContentType() != null) lesson.setContentType(dto.getContentType());
        if (dto.getContentUrl() != null) lesson.setContentUrl(dto.getContentUrl());
        if (dto.getContentText() != null) lesson.setContentText(dto.getContentText());
        if (dto.getOrderIndex() != null) lesson.setOrderIndex(dto.getOrderIndex());
        if (dto.getDurationMinutes() != null) lesson.setDurationMinutes(dto.getDurationMinutes());
    }
}