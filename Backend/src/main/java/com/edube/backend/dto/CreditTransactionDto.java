package com.edube.backend.dto;

import com.edube.backend.enums.TransactionTypes;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.CreditTransaction}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreditTransactionDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private BigDecimal amount;
    private TransactionTypes type;
    private String description;
    private Integer referenceId;
    private String referenceType;
    private LocalDateTime createdAt;
}