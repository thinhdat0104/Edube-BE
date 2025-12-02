package com.edube.backend.mapper;

import com.edube.backend.dto.MentorDto;
import com.edube.backend.model.Mentor;

public class MentorMapper {

    public static MentorDto toDto(Mentor mentor) {
        if (mentor == null) {
            return null;
        }
        MentorDto dto = new MentorDto();
        dto.setId(mentor.getId());
        dto.setBio(mentor.getBio());
        dto.setExpertiseAreas(mentor.getExpertiseAreas());
        dto.setRating(mentor.getRating());
        dto.setStatus(mentor.getStatus());
        dto.setApprovedAt(mentor.getApprovedAt());
        if (mentor.getUser() != null) {
            dto.setUser(UserMapper.toUserDto(mentor.getUser()));
        }
        return dto;
    }
}
