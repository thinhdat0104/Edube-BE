package com.edube.backend.dto;

import com.edube.backend.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentDto {
    private Integer id;
    private Integer learnerId;
    private Integer courseId;
    private Integer membershipId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private String externalReference;

    // --- THÊM ĐOẠN NÀY ---
    private String checkoutUrl;
    // --- KẾT THÚC ---
}