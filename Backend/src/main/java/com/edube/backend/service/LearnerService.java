package com.edube.backend.service;

import com.edube.backend.dto.CreditTransactionDto; // Thêm import này
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.enums.TransactionTypes;
import com.edube.backend.exception.InsufficientCreditException;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.model.Learner;
import com.edube.backend.model.User;
import com.edube.backend.repository.LearnerRepository;
import com.edube.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Transactional
public class LearnerService {
    private final LearnerRepository learnerRepository;
    private final UserRepository userRepository;
    private final CreditTransactionService creditTransactionService;

    /**
     * Create a new Learner
     */
    public LearnerDto createLearner(LearnerDto learnerDto) {
        // Validate user exists
        User user = userRepository.findById(learnerDto.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + learnerDto.getUser().getId()));

        // Create and save learner
        Learner learner = new Learner();
        learner.setUser(user);
        learner.setMajorField(learnerDto.getMajorField());
        learner.setEducationLevel(learnerDto.getEducationLevel());
        learner.setLearningPreferences(learnerDto.getLearningPreferences());

        // Set default credit balance if not provided
        if (learnerDto.getCreditBalance() != null) {
            learner.setCreditBalance(learnerDto.getCreditBalance());
        }

        Learner savedLearner = learnerRepository.save(learner);
        return convertToDto(savedLearner);
    }

    /**
     * Get a Learner by ID
     */
    @Transactional(readOnly = true)
    public LearnerDto getLearner(Integer id) {
        Learner learner = learnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + id));
        return convertToDto(learner);
    }

    /**
     * Get all Learners with pagination
     */
    @Transactional(readOnly = true)
    public Page<LearnerDto> getAllLearners(Pageable pageable) {
        return learnerRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    /**
     * Update an existing Learner
     */
    public LearnerDto updateLearner(Integer id, LearnerDto learnerDto) {
        Learner existingLearner = learnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + id));

        // Update basic fields
        existingLearner.setMajorField(learnerDto.getMajorField());
        existingLearner.setEducationLevel(learnerDto.getEducationLevel());
        existingLearner.setLearningPreferences(learnerDto.getLearningPreferences());

        // Update credit balance if provided
        if (learnerDto.getCreditBalance() != null) {
            existingLearner.setCreditBalance(learnerDto.getCreditBalance());
        }

        // Save and return updated learner
        Learner updatedLearner = learnerRepository.save(existingLearner);
        return convertToDto(updatedLearner);
    }

    /**
     * Delete a Learner
     */
    public void deleteLearner(Integer id) {
        Learner learner = learnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + id));
        learner.setStatus(AvailableStatus.inactive);
        learnerRepository.save(learner);
    }

    /**
     * Safely adjust a learner's credit balance with transaction logging
     * Uses database locking to ensure atomicity and prevent race conditions
     */
    @Transactional
    public Learner adjustCreditWithLog(Integer learnerId, BigDecimal amount, TransactionTypes type, String description) {
        // Lock the learner record to prevent concurrent updates
        Learner learner = learnerRepository.findByIdForUpdate(learnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + learnerId));

        BigDecimal currentBalance = learner.getCreditBalance() != null ? learner.getCreditBalance() : BigDecimal.ZERO;

        // Check for sufficient credit if spending
        if (type == TransactionTypes.spend && currentBalance.compareTo(amount) < 0) {
            throw new InsufficientCreditException("Insufficient credit balance: " + currentBalance +
                    ", required: " + amount);
        }

        // Adjust balance based on transaction type
        if (type == TransactionTypes.spend) {
            learner.setCreditBalance(currentBalance.subtract(amount));
        } else if (type == TransactionTypes.purchase || type == TransactionTypes.bonus || type == TransactionTypes.refund) {
            learner.setCreditBalance(currentBalance.add(amount));
        }

        // Save the updated learner
        Learner updatedLearner = learnerRepository.save(learner);

        // --- SỬA LỖI TẠI ĐÂY ---
        // Thay vì gọi creditTransactionService.log(...), chúng ta tạo một DTO
        // và gọi phương thức createCreditTransaction đã có sẵn.
        CreditTransactionDto transactionDto = new CreditTransactionDto();
        transactionDto.setLearner(new LearnerDto().setId(learnerId)); // Chỉ cần ID của learner
        transactionDto.setAmount(amount);
        transactionDto.setType(type);
        transactionDto.setDescription(description);

        creditTransactionService.createCreditTransaction(transactionDto);
        // --- KẾT THÚC SỬA LỖI ---

        return updatedLearner;
    }

    /**
     * Update learner credit balance through API
     */
    @Transactional
    public Map<String, Object> updateLearnerCredit(Integer learnerId, BigDecimal amount, TransactionTypes type, String description) {
        Learner updatedLearner = adjustCreditWithLog(learnerId, amount, type, description);

        // Return response with updated balance info
        return Map.of(
                "message", "Credit updated successfully",
                "newBalance", updatedLearner.getCreditBalance()
        );
    }


    /**
     * Convert Learner entity to DTO
     */
    private LearnerDto convertToDto(Learner learner) {
        LearnerDto dto = new LearnerDto();
        dto.setId(learner.getId());
        dto.setMajorField(learner.getMajorField());
        dto.setEducationLevel(learner.getEducationLevel());
        dto.setLearningPreferences(learner.getLearningPreferences());
        dto.setCreditBalance(learner.getCreditBalance());
        dto.setJoinedAt(learner.getJoinedAt());
        dto.setStatus(learner.getStatus());

        // Giữ nguyên logic đơn giản này, không cần thay đổi
        return dto;
    }
}