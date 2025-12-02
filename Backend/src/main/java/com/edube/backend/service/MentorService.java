package com.edube.backend.service;

import com.edube.backend.dto.MentorDto;
import com.edube.backend.dto.Response;
import com.edube.backend.dto.UserDto;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Mentor;
import com.edube.backend.model.User;
import com.edube.backend.repository.MentorRepository;
import com.edube.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.edube.backend.dto.LearnerDto; // <-- Thêm import
import com.edube.backend.exception.ResourceNotFoundException; // <-- Thêm import
import com.edube.backend.model.Learner; // <-- Thêm import
import com.edube.backend.repository.EnrollmentRepository; // <-- Thêm import
import org.springframework.data.domain.Page; // <-- Thêm import
import java.util.List; // <-- Thêm import

import java.time.LocalDateTime;

@Service
public class MentorService {
    @Autowired
    private MentorRepository mentorRepository;

    @Autowired
    private UserRepository userRepository;

    // --- THÊM REPOSITORY ---
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    // --- KẾT THÚC ---

    public Response createMentor(MentorDto mentorDto) {
        Response response = new Response();
        try {
            if (mentorDto.getUser().getId() == null) {
                throw new IllegalArgumentException("User ID must not be null");
            }
            User user = userRepository.getUserByIdAndIsActive(mentorDto.getUser().getId(), true);
            if (user == null) {
                throw new NullPointerException("User not found");
            }
            if (user.getMentor() != null) {
                throw new IllegalArgumentException("User is already a mentor");
            }
            if (user.getLearner() != null) {
                throw new IllegalArgumentException("User is already a learner");
            }

            Mentor mentor = new Mentor();
            mentor.setUser(user);
            mentor.setBio(mentorDto.getBio());
            mentor.setExpertiseAreas(mentorDto.getExpertiseAreas());
            mentor.setQualification(mentorDto.getQualification());
            mentorRepository.save(mentor);

            if (mentor.getId() > 0 ){
                response.setStatusCode(201);
                response.setMessage("Mentor created successfully");
                response.setMentor(mentorDto.setUser(new UserDto().setId(mentorDto.getUser().getId())));
            } else throw new Exception("Error creating mentor");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response getAllMentors(Pageable pageable) {
        Response response = new Response();
        try {
            response.setMentors(mentorRepository.findAll(pageable).map(mentor -> {
                MentorDto dto = new MentorDto();
                dto.setId(mentor.getId());
                dto.setBio(mentor.getBio());
                dto.setExpertiseAreas(mentor.getExpertiseAreas());
                dto.setQualification(mentor.getQualification());
                User user = mentor.getUser();
                if (user != null) {
                    dto.setUser(new UserDto()
                            .setId(user.getId())
                            .setUsername(user.getUsername())
                            .setEmail(user.getEmail())
                            .setFullName(user.getFullName())
                            .setAvatarUrl(user.getAvatarUrl())
                            .setCreatedAt(user.getCreatedAt())
                            .setPhone(user.getPhone()));
                }
                dto.setStatus(mentor.getStatus());
                return dto;
            }).toList());
            response.setStatusCode(200);
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response approveMentor(Integer mentorId) {
        Response response = new Response();
        try {
            Mentor mentor = mentorRepository.findById(mentorId)
                    .orElseThrow(() -> new NullPointerException("Mentor not found"));
            if (mentor.getStatus() == AvailableStatus.active) {
                throw new IllegalArgumentException("Mentor is already approved");
            } else if (mentor.getStatus() == AvailableStatus.deleted) {
                throw new IllegalArgumentException("Mentor not found");
            }
            mentor.setStatus(AvailableStatus.active);
            mentor.setApprovedAt(LocalDateTime.now());
            mentorRepository.save(mentor);
            response.setStatusCode(200);
            response.setMessage("Mentor approved successfully");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    // --- THÊM PHƯƠNG THỨC MỚI ---
    public Response getAllLearnersByMentorId(Integer mentorId, Pageable pageable) {
        Response response = new Response();
        try {
            // 1. Kiểm tra Mentor tồn tại
            if (!mentorRepository.existsById(mentorId)) {
                throw new ResourceNotFoundException("Mentor not found with id: " + mentorId);
            }

            // 2. Lấy danh sách Learner đã phân trang
            Page<Learner> learnersPage = enrollmentRepository.findDistinctLearnersByMentorId(mentorId, pageable);

            // 3. Chuyển đổi Learner sang LearnerDto (bao gồm thông tin User)
            List<LearnerDto> learnerDtos = learnersPage.getContent().stream()
                    .map(learner -> {
                        LearnerDto dto = new LearnerDto();
                        dto.setId(learner.getId());
                        dto.setMajorField(learner.getMajorField());
                        dto.setEducationLevel(learner.getEducationLevel());
                        dto.setCreditBalance(learner.getCreditBalance());
                        dto.setJoinedAt(learner.getJoinedAt());

                        User user = learner.getUser();
                        if (user != null) {
                            dto.setUser(new UserDto()
                                    .setId(user.getId())
                                    .setUsername(user.getUsername())
                                    .setEmail(user.getEmail())
                                    .setFullName(user.getFullName())
                                    .setAvatarUrl(user.getAvatarUrl())
                                    .setCreatedAt(user.getCreatedAt())
                                    .setPhone(user.getPhone()));
                        }
                        return dto;
                    }).toList();

            // 4. Tạo Response trả về
            response.setStatusCode(200);
            response.setMessage("Learners retrieved successfully");
            response.setLearners(learnerDtos); // Danh sách learner của trang hiện tại
            response.setTotalLearners((int) learnersPage.getTotalElements()); // Tổng số learner

        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }
    // --- KẾT THÚC ---

}
