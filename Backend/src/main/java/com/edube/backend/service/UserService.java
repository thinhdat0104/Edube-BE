package com.edube.backend.service;

import com.cloudinary.Cloudinary;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.dto.MentorDto;
import com.edube.backend.dto.Response;
import com.edube.backend.dto.UserDto;
import com.edube.backend.enums.SupportedFileTypes;
import com.edube.backend.mapper.UserMapper;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Mentor;
import com.edube.backend.model.User;
import com.edube.backend.repository.LearnerRepository;
import com.edube.backend.repository.MentorRepository;
import com.edube.backend.repository.UserRepository;
import com.edube.backend.util.RoleGetter;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MentorRepository mentorRepository;

    @Autowired
    private LearnerRepository learnerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Cloudinary cloudinary;

    private final String DEFAULT_AVATAR_URL = "https://res.cloudinary.com/edube/image/upload/v1761029280/avatar-default_lveozy.svg";

    public Response createUser(UserDto userDto) {
        Response response = new Response();
        try {
            if (userRepository.findByUsernameAndIsActive(userDto.getUsername(), true).isPresent()) {
                throw new Exception("User already exists");
            }
            if (userDto.getPassword().isEmpty()) {
                throw new Exception("Password must not be empty");
            }
            String encodedPassword = passwordEncoder.encode(userDto.getPassword().trim());
            User newUser = new User();
            newUser.setUsername(userDto.getUsername());
            newUser.setPassword(encodedPassword);
            newUser.setEmail(userDto.getEmail());
            newUser.setFullName(userDto.getFullName());
            newUser.setAvatarUrl(DEFAULT_AVATAR_URL);
            userRepository.save(newUser);
            if (newUser.getId() > 0) {
                UserDto newUserDto = new UserDto();
                newUserDto.setId(newUser.getId());
                newUserDto.setUsername(userDto.getUsername());
                newUserDto.setPassword(encodedPassword);
                response.setUser(newUserDto);
                response.setStatusCode(200);
            }
        } catch (Exception e) {
            response.setStatusCode(500);
            System.out.println("Error creating user: " + e.getMessage());
        }
        return response;
    }

    public Response getUserInformation(String username) {
        Response response = new Response();
        try {
            User user = userRepository.findByUsernameAndIsActive(username, true).orElse(null);
            if (user == null) {
                throw new Exception("User not found");
            }
            UserDto userDto = UserMapper.toUserDto(user);
            response.setUser(userDto);
            response.setRole(RoleGetter.getRoleFromUser(user));
            response.setStatusCode(200);
            response.setMessage("Success");
        } catch (Exception e) {
            response.setStatusCode(500);
            System.out.println("Error getting user information: " + e.getMessage());
        }
        return response;
    }

    public Response uploadAvatar(String username, MultipartFile avatarFile) {
        Response response = new Response();
        try {
            User user = userRepository.findByUsernameAndIsActive(username, true).orElse(null);
            if (user == null) {
                throw new Exception("User not found");
            }
            if (avatarFile.isEmpty()) throw new Exception("Avatar file is empty");
            String extension = FilenameUtils.getExtension(avatarFile.getOriginalFilename());
            if (!SupportedFileTypes.IMAGE.getFileTypes().contains(extension)) {
                throw new Exception("Unsupported file type " + extension +" for avatar upload");
            }
            var uploadResult = cloudinary.uploader().upload(avatarFile.getBytes(), Map.of());
            String avatarUrl = uploadResult.get("secure_url").toString();
            user.setAvatarUrl(avatarUrl);
            userRepository.save(user);
            response.setMessage("Avatar uploaded successfully");
            response.setStatusCode(200);
        } catch (Exception e) {
            response.setStatusCode(500);
            System.out.println("Error uploading avatar: " + e.getMessage());
        }
        return response;
    }

    public Response getMyProfile(String username) {
        Response response = new Response();
        try {
            User user = userRepository.findByUsernameAndIsActive(username, true).orElse(null);
            if (user == null) {
                throw new Exception("User not found");
            }
            UserDto userDto = new UserDto();
            userDto.setId(user.getId());
            userDto.setUsername(user.getUsername());
            userDto.setEmail(user.getEmail());
            userDto.setFullName(user.getFullName());
            userDto.setAvatarUrl(user.getAvatarUrl());
            userDto.setCreatedAt(user.getCreatedAt());
            userDto.setPhone(user.getPhone());
            if (user.getMentor() != null) {
                userDto.setMentor(getMentorProfile(user.getId()));
            }
            if (user.getLearner() != null) {
                userDto.setLearner(getLearnerProfile(user.getId()));
            }
            response.setUser(userDto);
            response.setStatusCode(200);
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    private LearnerDto getLearnerProfile(Integer id) {
        LearnerDto learnerDto = new LearnerDto();
        Learner learner = learnerRepository.getLearnerByUserId(id);
        if (learner != null) {
            learnerDto.setId(learner.getId());
            learnerDto.setCreditBalance(learner.getCreditBalance());
            learnerDto.setJoinedAt(learner.getJoinedAt());
            learnerDto.setEducationLevel(learner.getEducationLevel());
        }
        return learnerDto;
    }

    private MentorDto getMentorProfile(Integer id) {
        MentorDto mentorDto = new MentorDto();
        Mentor mentor = mentorRepository.getMentorByUserId(id);
        if (mentor != null) {
            mentorDto.setId(mentor.getId());
            mentorDto.setBio(mentor.getBio());
            mentorDto.setExpertiseAreas(mentor.getExpertiseAreas());
            mentorDto.setQualification(mentor.getQualification());
            mentorDto.setRating(mentor.getRating());
            mentorDto.setTotalStudents(mentor.getTotalStudents());
            mentorDto.setApprovedAt(mentor.getApprovedAt());
        }
        return mentorDto;
    }

}
