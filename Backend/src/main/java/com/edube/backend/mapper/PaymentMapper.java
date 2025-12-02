package com.edube.backend.mapper;

import com.edube.backend.dto.PaymentDto;
import com.edube.backend.model.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentDto toDto(Payment payment) {
        if (payment == null) return null;
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setLearnerId(payment.getLearner() != null ? payment.getLearner().getId() : null);
        dto.setCourseId(payment.getCourse() != null ? payment.getCourse().getId() : null);
        dto.setMembershipId(payment.getMembership() != null ? payment.getMembership().getId() : null);
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setExternalReference(payment.getExternalReference());
        dto.setCheckoutUrl(payment.getCheckoutUrl());
        return dto;
    }

    public Payment toEntity(PaymentDto dto) {
        if (dto == null) return null;
        Payment payment = new Payment();
        // NOTE: We don't map relationships like learner, course here.
        // That should be handled by the service layer.
        payment.setId(dto.getId());
        payment.setAmount(dto.getAmount());
        payment.setCurrency(dto.getCurrency());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setStatus(dto.getStatus());
        payment.setExternalReference(dto.getExternalReference());
        payment.setCheckoutUrl(dto.getCheckoutUrl());
        return payment;
    }
}