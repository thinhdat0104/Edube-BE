package com.edube.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.edube.backend.dto.LessonDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.LessonTypes;
import com.edube.backend.enums.SupportedFileTypes;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.LessonMapper;
import com.edube.backend.model.Lesson;
import com.edube.backend.model.Section;
import com.edube.backend.repository.LessonRepository;
import com.edube.backend.repository.SectionRepository;
import jakarta.transaction.Transactional;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class LessonService {

//    private static final String STORAGE_DIRECTORY = "D:\\Storage";

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private LessonMapper lessonMapper;

    @Autowired
    private Cloudinary cloudinary;

    public Response saveFile(LessonDto inputLesson, List<MultipartFile> fileToSave) {
        Response response = new Response();
        try {
            Section section = sectionRepository.getSectionById(inputLesson.getSection().getId());
            if (section == null) {
                throw new NullPointerException("Section not found");
            }
            if (fileToSave == null) {
                throw new NullPointerException("No file uploaded here");
            }
            List<String> filePaths = new ArrayList<>();
            for (MultipartFile file : fileToSave) {
                String extension = FilenameUtils.getExtension(file.getOriginalFilename());
                Map uploadResult;
                if(SupportedFileTypes.IMAGE.getFileTypes().contains(extension)
                || SupportedFileTypes.VIDEO.getFileTypes().contains(extension)) {
                    uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("resource_type", "auto",
                                                                                                    "use_filename", true));
                    if (SupportedFileTypes.IMAGE.getFileTypes().contains(extension)) {
                        inputLesson.setContentType(LessonTypes.image);
                    } else {
                        inputLesson.setContentType(LessonTypes.video);
                    }
                }
                else if(SupportedFileTypes.DOCUMENT.getFileTypes().contains(extension)) {
                    uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("resource_type", "raw",
                                                                                                    "use_filename", true,
                                                                                                    "public_id", file.getOriginalFilename()
                                                                                                    ));
                    inputLesson.setContentType(LessonTypes.document);
                } else throw new Exception("Unsupported file type " + extension +" for lesson upload");
                String fileUrl = uploadResult.get("secure_url").toString();
                filePaths.add(fileUrl);
            }
            inputLesson.setContentUrl(String.join(",", filePaths));
            if (inputLesson.getOrderIndex() == null) {
                Integer maxOrderIndex = lessonRepository.findMaxOrderIndexBySectionId(section.getId());
                inputLesson.setOrderIndex((maxOrderIndex == null) ? 1 : maxOrderIndex + 1);
            }
            Lesson newLesson = lessonMapper.toEntity(inputLesson);
            newLesson.setSection(section);
            //New setup will be implemented later
            lessonRepository.save(newLesson);
            if (newLesson.getId() > 0) {
                response.setStatusCode(200);
                response.setMessage("File uploaded successfully!");
            } else throw new Exception("Lesson could not be saved!");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

//    public FileSystemResource getDownloadFile(String fileName, Integer id) {
//        Response response = new Response();
//        try {
//            Lesson lesson = lessonRepository.getLessonById(id);
//            URL fileUrl = new URL(url);
//                InputStream inputStream = fileUrl.openStream();
//
//                HttpHeaders headers = new HttpHeaders();
//                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
//
//                return ResponseEntity.ok()
//                        .headers(headers)
//                        .contentType(MediaType.APPLICATION_OCTET_STREAM) // Or specific media type
//                        .body(new InputStreamResource(inputStream));
//        } catch (Exception e) {
//            response.setStatusCode(400);
//            response.setMessage(e.getMessage());
//        }
//        return null;
//    }
//    @Transactional
//    public List<LessonDto> getLessonsByCourse(Integer courseId) {
//        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
//                .stream()
//                .map(lessonMapper::toDto)
//                .collect(Collectors.toList());
//    }

    @Transactional
    public LessonDto getLessonById(Integer id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + id));
        return lessonMapper.toDto(lesson);
    }

    @Transactional
    public LessonDto createLesson(LessonDto lessonDto) {
        Section section = sectionRepository.getSectionById(lessonDto.getSection().getId());
        if (section == null) {
            throw new ResourceNotFoundException("Course not found");
        }

        if (lessonRepository.existsByTitleAndSectionId(lessonDto.getTitle(), section.getId())) {
            throw new IllegalArgumentException("Lesson with this title already exists in the course");
        }

        if (lessonDto.getOrderIndex() == null) {
            Integer maxOrderIndex = lessonRepository.findMaxOrderIndexBySectionId(section.getId());
            lessonDto.setOrderIndex((maxOrderIndex == null) ? 1 : maxOrderIndex + 1);
        }

        Lesson lesson = lessonMapper.toEntity(lessonDto);
        lesson = lessonRepository.save(lesson);
        return lessonMapper.toDto(lesson);
    }

    @Transactional
    public LessonDto updateLesson(Integer id, LessonDto lessonDto) {
        Lesson existingLesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        if (lessonDto.getSection() != null && lessonDto.getSection().getId() != null) {
            Section section = sectionRepository.getSectionById(lessonDto.getSection().getId());
            if (section == null) {
                throw new ResourceNotFoundException("Section not found");
            }
        }

        lessonMapper.updateEntityFromDto(lessonDto, existingLesson);
        existingLesson = lessonRepository.save(existingLesson);
        return lessonMapper.toDto(existingLesson);
    }

    @Transactional
    public void deleteLesson(Integer id) {
        if (!lessonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lesson not found");
        }
        lessonRepository.deleteById(id);
    }

    public Response getLessonsBySectionId(Integer sectionId) {
        Response response = new Response();
        try {
            Section section = sectionRepository.getSectionById(sectionId);
            if (section == null) {
                throw new NullPointerException("Section not found section id: " + sectionId);
            }
            response.setStatusCode(200);
            response.setMessage("Success");
            response.setLessons(
                    lessonRepository.findBySectionIdOrderByOrderIndexDesc(sectionId)
                            .stream()
                            .map(lessonMapper::toDto)
                            .toList()
            );
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }
}
