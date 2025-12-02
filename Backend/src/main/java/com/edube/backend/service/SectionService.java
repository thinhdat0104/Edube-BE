package com.edube.backend.service;

import com.edube.backend.dto.Response;
import com.edube.backend.dto.SectionDto;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.mapper.SectionMapper;
import com.edube.backend.model.Course;
import com.edube.backend.model.Section;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // Thêm annotation này
public class SectionService {

    //--- START: SỬA LỖI ---
    // Bỏ @Autowired và thêm "final" để sử dụng Constructor Injection
    private final SectionRepository sectionRepository;
    private final CourseRepository courseRepository;
    private final SectionMapper sectionMapper; // Thêm SectionMapper vào đây
    //--- END: SỬA LỖI ---

    public Response createSection(SectionDto sectionDto) {
        Response response = new Response();
        try {
            Course course = courseRepository.findByIdAndStatus(sectionDto.getCourse().getId(), AvailableStatus.active);
            if (course == null) {
                throw new NullPointerException("Course not found course id: " + sectionDto.getCourse().getId());
            }
            Section existingSection = sectionRepository.findByCourseIdAndTitle(sectionDto.getCourse().getId(), sectionDto.getTitle());
            if (existingSection != null) {
                throw new Exception("Section with title '" + sectionDto.getTitle() + "' already exists in this course.");
            }

            Section section = new Section();
            section.setCourse(course);
            section.setTitle(sectionDto.getTitle());
            section.setDescription(sectionDto.getDescription());
            if (sectionDto.getOrderIndex() == null) {
                Integer maxOrderIndex = sectionRepository.findMaxOrderIndexByCourseId(section.getCourse().getId());
                // Xử lý trường hợp đây là section đầu tiên
                section.setOrderIndex(maxOrderIndex == null ? 1 : maxOrderIndex + 1);
            } else {
                section.setOrderIndex(sectionDto.getOrderIndex());
            }
            sectionRepository.save(section);

            if (section.getId() == null) {
                throw new Exception("Failed to create section");
            } else {
                response.setStatusCode(201);
                response.setMessage("Section created successfully");
                //--- START: SỬA LỖI ---
                // Sử dụng instance 'sectionMapper' đã được tiêm vào
                response.setSection(sectionMapper.toDto(section));
                //--- END: SỬA LỖI ---
            }
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response getSectionsByCourseId(Integer courseId) {
        Response response = new Response();
        try {
            Course course = courseRepository.findById(courseId).orElse(null);
            if (course == null) {
                throw new NullPointerException("Course not found course id: " + courseId);
            }
            response.setStatusCode(200);
            response.setMessage("Sections retrieved successfully");
            response.setSections(
                    sectionRepository.findByCourseIdOrderByOrderIndexDesc(courseId)
                            .stream()
                            //--- START: SỬA LỖI ---
                            // Sử dụng instance 'sectionMapper' đã được tiêm vào
                            .map(sectionMapper::toDto)
                            //--- END: SỬA LỖI ---
                            .toList()
            );
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response updateSection(SectionDto sectionDto) {
        Response response = new Response();
        try {
            Section section = sectionRepository.findById(sectionDto.getId()).orElse(null);
            if (section == null) {
                throw new NullPointerException("Section not found section id: " + sectionDto.getId());
            }
            section.setTitle(sectionDto.getTitle());
            section.setDescription(sectionDto.getDescription());
            section.setOrderIndex(sectionDto.getOrderIndex());
            sectionRepository.save(section);

            response.setStatusCode(200);
            response.setMessage("Section updated successfully");
            response.setSection(sectionMapper.toDto(section));
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response deleteSection(Integer sectionId) {
        Response response = new Response();
        try {
            Section section = sectionRepository.findById(sectionId).orElse(null);
            if (section == null) {
                throw new NullPointerException("Section not found section id: " + sectionId);
            }
            if (section.getLessons() != null && !section.getLessons().isEmpty()) {
                throw new Exception("Cannot delete section with existing lessons, please contact admin for support");
            }
            sectionRepository.delete(section);
            response.setStatusCode(204);
            response.setMessage("Section deleted successfully");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }
}