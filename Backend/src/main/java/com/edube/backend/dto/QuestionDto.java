package com.edube.backend.dto;

import com.edube.backend.enums.QuestionTypes;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionDto {
    private Integer id;
    private Integer quizId;
    private String questionText;
    private QuestionTypes questionType;
    private String options;
    private String correctAnswers;
    private String explanation;
    private Integer points;
    private Boolean isAiGenerated;
    private Integer orderIndex;
}
