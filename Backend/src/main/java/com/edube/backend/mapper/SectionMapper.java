package com.edube.backend.mapper;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.SectionDto;
import com.edube.backend.model.Course;
import com.edube.backend.model.Section;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SectionMapper {

    private final LessonMapper lessonMapper;

    public SectionDto toDto(Section section) {
        if (section == null) return null;

        CourseDto courseDto = new CourseDto();
        if (section.getCourse() != null) {
            courseDto.setId(section.getCourse().getId());
            courseDto.setTitle(section.getCourse().getTitle());
        }

        SectionDto sectionDto = new SectionDto()
                .setId(section.getId())
                .setTitle(section.getTitle())
                .setDescription(section.getDescription())
                .setOrderIndex(section.getOrderIndex())
                .setCreatedAt(section.getCreatedAt())
                .setUpdatedAt(section.getUpdatedAt())
                .setCourse(courseDto);

        if (section.getLessons() != null) {
            sectionDto.setLessons(section.getLessons().stream()
                    .map(lessonMapper::toDto)
                    .collect(Collectors.toList()));
        }

        return sectionDto;
    }

    public Section toEntity(SectionDto dto) {
        if (dto == null) return null;

        Section section = new Section();
        updateEntityFromDto(dto, section);
        return section;
    }

    public void updateEntityFromDto(SectionDto dto, Section section) {
        if (dto == null || section == null) return;

        if (dto.getTitle() != null) section.setTitle(dto.getTitle());
        if (dto.getDescription() != null) section.setDescription(dto.getDescription());
        if (dto.getOrderIndex() != null) section.setOrderIndex(dto.getOrderIndex());
        if (dto.getCourse() != null && dto.getCourse().getId() != null) {
            Course course = new Course();
            course.setId(dto.getCourse().getId());
            section.setCourse(course);
        }
    }
}