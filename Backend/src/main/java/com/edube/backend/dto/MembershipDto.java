package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.Membership}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MembershipDto implements Serializable {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer durationDays;
    private String features;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private List<LearnerMembershipDto> learnerMemberships;
//    private List<Payment> payments;
}