package com.edube.backend.mapper;

import com.edube.backend.dto.CreditTransactionDto;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.model.CreditTransaction;
import com.edube.backend.model.Learner;
import org.springframework.stereotype.Component;

@Component
public class CreditTransactionMapper {

    public CreditTransactionDto toDto(CreditTransaction transaction) {
        if (transaction == null) return null;
        CreditTransactionDto dto = new CreditTransactionDto();
        dto.setId(transaction.getId());
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setDescription(transaction.getDescription());
        dto.setReferenceId(transaction.getReferenceId());
        dto.setReferenceType(transaction.getReferenceType());
        dto.setCreatedAt(transaction.getCreatedAt());
        if (transaction.getLearner() != null) {
            dto.setLearner(new LearnerDto().setId(transaction.getLearner().getId()));
        }
        return dto;
    }

    public CreditTransaction toEntity(CreditTransactionDto dto) {
        if (dto == null) return null;
        CreditTransaction transaction = new CreditTransaction();
        transaction.setId(dto.getId());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setDescription(dto.getDescription());
        transaction.setReferenceId(dto.getReferenceId());
        transaction.setReferenceType(dto.getReferenceType());
        if (dto.getLearner() != null && dto.getLearner().getId() != null) {
            Learner learner = new Learner();
            learner.setId(dto.getLearner().getId());
            transaction.setLearner(learner);
        }
        return transaction;
    }
}