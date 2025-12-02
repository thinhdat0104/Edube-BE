package com.edube.backend.controller;

import com.edube.backend.dto.LearnerDto;
import com.edube.backend.enums.TransactionTypes;
import com.edube.backend.exception.InsufficientCreditException;
import com.edube.backend.service.LearnerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Map;

/**
 * REST controller for managing Learner operations
 */
@RestController
@RequestMapping("/api/learners")
@RequiredArgsConstructor
public class LearnerController {

    private final LearnerService learnerService;
    
    /**
     * Get a Learner by ID
     * GET /api/learners/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<LearnerDto> getLearner(@PathVariable Integer id) {
        LearnerDto learner = learnerService.getLearner(id);
        return ResponseEntity.ok(learner);
    }
    
    /**
     * Get all Learners with pagination
     * GET /api/learners
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MENTOR')")
    public ResponseEntity<Page<LearnerDto>> getAllLearners(Pageable pageable) {
        Page<LearnerDto> learners = learnerService.getAllLearners(pageable);
        return ResponseEntity.ok(learners);
    }
    
    /**
     * Update a Learner
     * PUT /api/learners/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<LearnerDto> updateLearner(
            @PathVariable Integer id,
            @Valid @RequestBody LearnerDto learnerDto) {
        LearnerDto updatedLearner = learnerService.updateLearner(id, learnerDto);
        return ResponseEntity.ok(updatedLearner);
    }
    
    /**
     * Delete a Learner
     * DELETE /api/learners/{id}
     */
    @DeleteMapping("/{id}")
//    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteLearner(@PathVariable Integer id) {
        learnerService.deleteLearner(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Update a learner's credit balance
     * PATCH /api/learners/{id}/credit
     */
    @PatchMapping("/{id}/credit")
//    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateLearnerCredit(
            @PathVariable Integer id,
            @Valid @RequestBody CreditUpdateRequest request) {
        try {
            Map<String, Object> response = learnerService.updateLearnerCredit(
                    id,
                    request.getAmount(),
                    request.getType(),
                    request.getDescription()
            );
            return ResponseEntity.ok(response);
        } catch (InsufficientCreditException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Credit update request payload
     */
    @Data
    public static class CreditUpdateRequest {
        private BigDecimal amount;
        private TransactionTypes type;
        private String description;
    }

}